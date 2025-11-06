package com.compilers.edu.ast.dramatic_structure;

import java.util.List;
import java.util.Map;

import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public record Play(Map<String, Player> cast, List<Tagged<Act>> script) { }
