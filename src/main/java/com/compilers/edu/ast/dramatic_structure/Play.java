package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.util.Player;

public record Play(List<Player> cast, List<Act> script) { }
