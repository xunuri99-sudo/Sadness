package tech.sadnes.server;

import org.java_websocket.WebSocket;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.server.WebSocketServer;
import tech.sadnes.server.crypto.FrameCipher;
import tech.sadnes.server.packet.*;

import java.net.InetSocketAddress;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.UnaryOperator;

public class ServerMain {
    private static final String SECRET_KEY = System.getenv("SADNES_SECRET_KEY") != null ? System.getenv("SADNES_SECRET_KEY") : "ih72PmYNnZ3mmi5x/z1i9f4mVTc+99Yh7QMSzylyxUU=";

    static class Session {
        WebSocket conn;
        ProtocolState state = ProtocolState.HANDSHAKE;
        int uid;
        String username;
        String avatarUrl;
        String partyCode;
        ScheduledFuture<?> keepAlive;
    }

    private static final Map<WebSocket, Session> sessions = new ConcurrentHashMap<>();
    private static final Map<Integer, Session> byUid = new ConcurrentHashMap<>();
    private static final Map<String, Set<Integer>> parties = new ConcurrentHashMap<>();
    private static final Map<String, Integer> partyLeader = new ConcurrentHashMap<>();
    private static final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(2);

    public static void main(String[] args) {
        Packets.ensureInitialized();
        int port;
        String envPort = System.getenv("PORT");
        if (envPort != null && !envPort.isBlank()) {
            port = Integer.parseInt(envPort.trim());
        } else if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        } else {
            port = 8765;
        }
        final int finalPort = port;
        WebSocketServer server = new WebSocketServer(new InetSocketAddress(finalPort)) {
            @Override
            public void onOpen(WebSocket conn, ClientHandshake handshake) {
                Session s = new Session();
                s.conn = conn;
                sessions.put(conn, s);
            }

            @Override
            public void onClose(WebSocket conn, int code, String reason, boolean remote) {
                Session s = sessions.remove(conn);
                if (s != null && s.uid != 0) {
                    byUid.remove(s.uid);
                    if (s.partyCode != null) {
                        leaveParty(s);
                    }
                }
            }

            @Override
            public void onMessage(WebSocket conn, String message) {
                Session s = sessions.get(conn);
                if (s == null) return;
                FrameCipher cipher = new FrameCipher(SECRET_KEY);
                UnaryOperator<String> dec = cipher::decrypt;
                UnaryOperator<String> enc = cipher::encrypt;
                String plain;
                try {
                    plain = dec.apply(message);
                } catch (Exception e) {
                    conn.close();
                    return;
                }
                Packet packet;
                try {
                    packet = PacketCodec.decode(s.state, PacketDirection.SERVERBOUND, plain);
                } catch (Exception e) {
                    conn.close();
                    return;
                }
                try { handlePacket(s, packet, enc); } catch (Exception e) { conn.close(); return; }
            }

            @Override
            public void onError(WebSocket conn, Exception ex) {
                System.out.println("error: " + ex);
            }

            @Override
            public void onStart() {
                System.out.println("server started on port " + finalPort);
            }
        };
        server.start();
    }

    private static void handlePacket(Session s, Packet packet, UnaryOperator<String> enc) {
        WebSocket conn = s.conn;
        if (packet instanceof HandshakePacket) {
            send(conn, enc, new HandshakeResultPacket(true, 12, "ok"));
            s.state = ProtocolState.AUTH;
        } else if (packet instanceof AuthRequestPacket p) {
            s.uid = p.getUid();
            s.username = p.getUsername();
            s.avatarUrl = p.getAvatarUrl();
            byUid.put(s.uid, s);
            send(conn, enc, new AuthResultPacket(true, s.uid, "ok"));
            s.state = ProtocolState.MAIN;
            send(conn, enc, PartyStatePacket.empty());
            startKeepAlive(s, enc);
        } else if (packet instanceof KeepAliveResponsePacket) {
            // ignore
        } else if (packet instanceof PartyCreatePacket) {
            String code = generateCode();
            s.partyCode = code;
            parties.put(code, new CopyOnWriteArraySet<>(List.of(s.uid)));
            partyLeader.put(code, s.uid);
            send(conn, enc, new PartyResultPacket(true, code));
            broadcastPartyState(code, enc);
        } else if (packet instanceof PartyInvitePacket p) {
            Session target = findSessionByUsername(p.getUsername() == null ? "" : p.getUsername());
            // PartyInvitePacket field? check
            if (target != null && target.partyCode != null) {
                // send invite received to target
                send(target.conn, enc, new PartyInviteReceivedPacket(s.username, target.partyCode));
                send(conn, enc, new PartyResultPacket(true, "invited"));
            } else if (target != null) {
                // if inviter in party, invite to that party
                if (s.partyCode != null) {
                    send(target.conn, enc, new PartyInviteReceivedPacket(s.username, s.partyCode));
                    send(conn, enc, new PartyResultPacket(true, "invited"));
                } else {
                    send(conn, enc, new PartyResultPacket(false, "not in party"));
                }
            } else {
                send(conn, enc, new PartyResultPacket(false, "user not found"));
            }
        } else if (packet instanceof PartyJoinPacket p) {
            String code = p.getCode();
            if (parties.containsKey(code)) {
                if (s.partyCode != null) leaveParty(s);
                s.partyCode = code;
                parties.get(code).add(s.uid);
                send(conn, enc, new PartyResultPacket(true, "joined"));
                broadcastPartyState(code, enc);
            } else {
                send(conn, enc, new PartyResultPacket(false, "party not found"));
            }
        } else if (packet instanceof PartyLeavePacket) {
            if (s.partyCode != null) {
                leaveParty(s);
                send(conn, enc, new PartyResultPacket(true, "left"));
                send(conn, enc, PartyStatePacket.empty());
            }
        } else if (packet instanceof PartyDisbandPacket) {
            if (s.partyCode != null && partyLeader.get(s.partyCode) != null && partyLeader.get(s.partyCode) == s.uid) {
                String code = s.partyCode;
                // notify members
                for (int uid : parties.get(code)) {
                    Session ms = byUid.get(uid);
                    if (ms != null) {
                        ms.partyCode = null;
                        send(ms.conn, enc, new PartyResultPacket(true, "disbanded"));
                        send(ms.conn, enc, PartyStatePacket.empty());
                    }
                }
                parties.remove(code);
                partyLeader.remove(code);
            } else {
                send(conn, enc, new PartyResultPacket(false, "not leader"));
            }
        } else if (packet instanceof PartyKickPacket p) {
            String code = s.partyCode;
            if (code != null && partyLeader.get(code) != null && partyLeader.get(code) == s.uid) {
                int targetUid = p.getUid();
                Session target = byUid.get(targetUid);
                if (target != null && target.partyCode != null && target.partyCode.equals(code)) {
                    target.partyCode = null;
                    parties.get(code).remove(targetUid);
                    send(target.conn, enc, new PartyResultPacket(true, "kicked"));
                    send(target.conn, enc, PartyStatePacket.empty());
                    broadcastPartyState(code, enc);
                    send(conn, enc, new PartyResultPacket(true, "kicked"));
                } else {
                    send(conn, enc, new PartyResultPacket(false, "not in party"));
                }
            } else {
                send(conn, enc, new PartyResultPacket(false, "not leader"));
            }
        } else if (packet instanceof PartySyncRequestPacket) {
            if (s.partyCode != null) {
                broadcastPartyState(s.partyCode, enc);
            } else {
                send(conn, enc, PartyStatePacket.empty());
            }
        } else if (packet instanceof UserSearchPacket p) {
            String query = p.getQuery() == null ? "" : p.getQuery().toLowerCase();
            boolean lookup = p.getLogins() != null && !p.getLogins().isEmpty();
            List<UserInfo> users = new ArrayList<>();
            for (Session os : sessions.values()) {
                if (os.uid == 0 || os.username == null) continue;
                if (lookup) {
                    if (p.getLogins().contains(os.username)) {
                        users.add(new UserInfo(os.username, os.avatarUrl == null ? "" : os.avatarUrl));
                    }
                } else {
                    if (query.isEmpty() || os.username.toLowerCase().contains(query)) {
                        users.add(new UserInfo(os.username, os.avatarUrl == null ? "" : os.avatarUrl));
                    }
                }
            }
            send(conn, enc, new UserSearchResultPacket(p.getQuery() == null ? "" : p.getQuery(), lookup, users));
        } else {
            // ignore other packets
        }
    }

    private static void leaveParty(Session s) {
        String code = s.partyCode;
        if (code == null) return;
        Set<Integer> members = parties.get(code);
        if (members != null) {
            members.remove(s.uid);
            if (members.isEmpty() || (partyLeader.get(code) != null && partyLeader.get(code) == s.uid)) {
                // disband if leader leaves
                for (int uid : new ArrayList<>(members)) {
                    Session ms = byUid.get(uid);
                    if (ms != null) {
                        ms.partyCode = null;
                        // best effort notify
                    }
                }
                parties.remove(code);
                partyLeader.remove(code);
            } else {
                broadcastPartyState(code, new FrameCipher(SECRET_KEY)::encrypt);
            }
        }
        s.partyCode = null;
    }

    private static void broadcastPartyState(String code, UnaryOperator<String> enc) {
        Set<Integer> members = parties.get(code);
        if (members == null) return;
        int leader = partyLeader.getOrDefault(code, 0);
        List<PartyMember> list = new ArrayList<>();
        for (int uid : members) {
            Session ms = byUid.get(uid);
            if (ms != null) {
                list.add(new PartyMember(uid, ms.username, true));
            }
        }
        PartyStatePacket pkt = new PartyStatePacket(true, code, leader, list);
        for (int uid : members) {
            Session ms = byUid.get(uid);
            if (ms != null) {
                send(ms.conn, enc, pkt);
            }
        }
    }

    private static void startKeepAlive(Session s, UnaryOperator<String> enc) {
        s.keepAlive = scheduler.scheduleAtFixedRate(() -> {
            if (s.conn.isOpen()) {
                send(s.conn, enc, new KeepAlivePacket(System.nanoTime(), System.currentTimeMillis()));
            }
        }, 5, 5, TimeUnit.SECONDS);
    }

    private static void send(WebSocket conn, UnaryOperator<String> enc, Packet packet) {
        try {
            conn.send(enc.apply(PacketCodec.encode(packet)));
        } catch (Exception e) {
            System.out.println("send fail: " + e);
        }
    }

    private static Session findSessionByUsername(String name) {
        for (Session s : sessions.values()) {
            if (s.username != null && s.username.equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    private static String generateCode() {
        return "P" + (100000 + new Random().nextInt(900000));
    }
}

