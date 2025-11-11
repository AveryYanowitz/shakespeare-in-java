package com.compilers.edu.ast.dramatic_structure;

import java.util.SortedMap;

import com.compilers.edu.ast.elements.Statement;
import com.compilers.edu.util.Player;
import com.compilers.edu.util.RomanNumeral;

public record Line(SortedMap<RomanNumeral, Statement> stmts, Player speaker) { }