package com.send.xpower.commands;

import com.send.xpower.api.FriendManager;
import com.send.xpower.api.command.Command;
import com.send.xpower.api.lite.Chat;

public class FriendCommand extends Command {
    public FriendCommand() {
        super("Friends", "friend", "f");
    }

    @Override
    public void execute(String[] args) {
        try {
            if (args.length > 1) {
                String e = args[1].toLowerCase();
                switch (e) {
                    case "add":
                        if (args.length > 2) {
                            String s3 = args[2];
                            if (s3.isEmpty()) {
                                Chat.print("The name is empty.");
                                return;
                            }

                            if (FriendManager.isFriend(s3)) {
                                Chat.print("This player is already your friend.");
                            } else {
                                FriendManager.addFriend(s3);
                                Chat.print(s3 + " is now your friend.");
                            }

                            return;
                        }

                        Chat.print("Usage: friend add <name>");
                        return;
                    case "remove":
                        if (args.length > 2) {
                            String s2 = args[2];
                            if (FriendManager.removeFriend(s2)) {
                                Chat.print(s2 + " is no longer your friend.");
                            } else {
                                Chat.print("This player is not your friend and cannot be removed.");
                            }

                            return;
                        }

                        Chat.print("Usage: friend remove <name>");
                        return;
                    case "clear":
                        FriendManager.clearFriends();
                        Chat.print("Removed " + FriendManager.getFriendCount() + " friends.");
                        return;
                    case "list":
                        Chat.print("Friend list:");

                        for (String s1 : FriendManager.getFriends()) {
                            Chat.print("> " + s1);
                        }

                        Chat.print("You have " + FriendManager.getFriendCount() + " friends.");
                        return;
                    default:
                        Chat.print("Usage: friend <add/remove/list/clear>");
                        return;
                }
            }
        } catch (Throwable throwable) {
            Chat.print("An error occurred: " + throwable.getMessage());
        }

        Chat.print("Usage: friend <add/remove/list/clear>");
    }
}
