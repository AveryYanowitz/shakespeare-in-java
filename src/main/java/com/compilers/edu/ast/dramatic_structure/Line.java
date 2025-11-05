package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.ast.elements.Sentence;
import com.compilers.edu.util.Player;

public record Line(List<Sentence> stmts, Player speaker) { }