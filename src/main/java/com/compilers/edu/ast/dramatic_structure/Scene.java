package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.util.Tagged;

public record Scene(String numeral, List<Tagged<Line>> lines) {}
