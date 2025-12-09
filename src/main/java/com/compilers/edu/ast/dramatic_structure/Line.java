package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.interp.Player;

public record Line(List<Statement> stmts, Player speaker) { }