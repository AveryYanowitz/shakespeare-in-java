package com.compilers.edu.ast.dramatic_structure;

import java.util.Map;

import com.compilers.edu.util.RomanNumeral;

public record Scene(Map<RomanNumeral, Line> lines) {}
