package com.compilers.edu.exceptions;

import com.compilers.edu.util.LocationMaker;
import com.compilers.edu.util.Player;

public class StagingException extends RuntimeException {
    public StagingException(Player player, String issueWithPlayer, long loc) {
		String locString = LocationMaker.toString(loc);
		super(player.getName() + " is " + issueWithPlayer + " (at " + locString+")");
	}

	public StagingException(String message, long loc) {
		String locString = LocationMaker.toString(loc);
		super(message+" at "+locString);
	}
}
