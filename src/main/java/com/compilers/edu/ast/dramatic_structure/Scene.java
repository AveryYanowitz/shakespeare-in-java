package com.compilers.edu.ast.dramatic_structure;

import java.util.SortedMap;

import com.compilers.edu.util.RomanNumeral;

public record Scene(SortedMap<RomanNumeral, Line> lines) {}
