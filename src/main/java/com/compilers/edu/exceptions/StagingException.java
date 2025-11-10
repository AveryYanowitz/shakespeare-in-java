package com.compilers.edu.exceptions;

import com.compilers.edu.util.Location;
import com.compilers.edu.util.Player;

public class StagingException extends RuntimeException {
    public StagingException(Player player, String issueWithPlayer, Location location) {
		super(player.getName() + " is " + issueWithPlayer + " (at " + location+")");
	}

	public StagingException(String message, Location loc) {
		super(message+" at "+loc);
	}
}
