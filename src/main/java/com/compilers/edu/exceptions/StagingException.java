package com.compilers.edu.exceptions;

import com.compilers.edu.interp.Player;
import com.compilers.edu.locations.Locator;

public class StagingException extends RuntimeException {
    public StagingException(Player player, String issueWithPlayer, long loc) {
		String locString = Locator.toString(loc);
		super(player.name() + " is " + issueWithPlayer + " (at " + locString+")");
	}

	public StagingException(String message, long loc) {
		String locString = Locator.toString(loc);
		super(message+" at "+locString);
	}
}
