package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public record Play(List<Player> cast, List<Tagged<Act>> script) { }
