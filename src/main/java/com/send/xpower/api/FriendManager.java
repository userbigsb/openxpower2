package com.send.xpower.api;

import java.util.Collections;
import java.util.HashMap;
import java.util.Set;

public class FriendManager {
    private static final Set<String> friends = Collections.newSetFromMap(new HashMap<>());

    public static void addFriend(String friend) {
        friends.add(friend);
    }

    public static boolean removeFriend(String friend) {
        return friends.remove(friend);
    }

    public static boolean isFriend(String friend) {
        return friends.contains(friend);
    }

    public static Set<String> getFriends() {
        return Collections.unmodifiableSet(friends);
    }

    public static int getFriendCount() {
        return friends.size();
    }

    public static void clearFriends() {
        friends.clear();
    }
}
