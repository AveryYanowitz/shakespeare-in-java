package com.compilers.edu.ast.dramatic_structure;

import java.util.List;

import com.compilers.edu.util.Tagged;

public record Act(int number, List<Tagged<Scene>> scenes) {}
