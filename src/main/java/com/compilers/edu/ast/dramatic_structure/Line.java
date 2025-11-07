package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.Tagged;

public record Line(List<Tagged<? extends Statement>> stmts, Player speaker) { }