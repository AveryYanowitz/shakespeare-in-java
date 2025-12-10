# Shakespeare: Beyond Canon
This project is an interpreter based on the Shakespeare Programming Language (SPL), following as closely as possible the specifications, explicit and implicit, of [the original documentation](https://web.archive.org/web/20220721085340/http://shakespearelang.sourceforge.net/report/shakespeare/shakespeare.html), with one major exception: I have added function calls that implement a "branch and link" mechanism. (See **SPL Documentation** section for more information.)

## Getting Started
### Project Outline
This project is written in Java 25; you will need the corresponding JDK/JRE in order to run it, as well as Maven, the  build tool I used. 

In addition to the typical Maven filepath under `src/main/java`, there is also an `src/main/antlr4` package that contains the lexer and parser grammars of this language, using ANTLR4. The ANTLR4 dependency is already included in the Maven build file, so it should work automatically. `src/lib` contains data files used to verify the accuracy of variable names and noun phrases, while `src/main/resources` contains example SPL programs. (See **Example Programs** below for more information.)

There are three runnable files in this project, all in the `main` package. All three files, when run, will query the user for input in the default `System.in`. Once you've typed your input, press CTRL+D to submit it. The program will attempt to parse it as the name of a file in `src/main/resources`; if this fails, it will treat it as an SPL program in itself. (If you attempt to input a file name and get an incomprehensible parsing error, it likely means the file was not found.)

### LexParseMain
`LexParseMain` will attempt to separate the input program into tokens, then assemble these into a concrete parse tree. It will then print this tree vertically, with each node followed directly by its children; children are one indentation level greater than their parents. For non-terminal nodes, it will only have the class; for others, it will list the ANTLR4 token display name.

### AstMain
`AstMain` takes the input program and parses it into a concrete parse tree. If this succeeds, it will then attempt to build an abstract syntax tree, which will be composed of acts, divided into scenes, and further subdivided into lines. It will print out labels for each act and scene, and the record composing each line. This may be difficult to read, and is useful mainly for debugging purposes.

### InterpMain
`InterpMain` is the program most users will want to run. It takes the input program and parses it into a concrete parse tree, then an AST. If both steps succeed, it will interpret the AST using the `interp.Interpreter` class.



## File Reading
The `file_reading` package only has two programs: `FileUtil` and `GetPlyrNames`. The former is a collection of utility functions for reading text files into various data structures, and for augmenting CSVs; the latter is an extremely specific tool that I used once, to convert the `allchars.html` file into `allchars.txt`. It never needs to be run again, but I included it here for posterity. 




## Abstract Syntax
### `ast` Package
The abstract syntax of SPL has two categories: dramatic structure and elements. Dramatic structure corresponds to the play (the program), and the Acts that compose it. Acts are in turn divided into Scenes, which are lists of Lines. A Line is a list of commands. Elements are those commands: statements (both dialogue and stage directions) as well as expressions and operators. In other words, dramatic structure includes everything that can be branched or returned to, while elements include everything more granular.

### `build_ast` Package
The `build_ast` package has a single file, the aptly-named `AstBuilder.java`. This takes a `ShakespeareParser.PlayContext` and recursively builds all of its component pieces. Before getting into the meat of the program, it parses the dramatis personae, which is a list of the variables in the program; if any variables are not named after Shakespeare characters, an error will be thrown, and AST construction will cease. Assuming all variables are valid, this process will yield the play's cast, equivalent to what less cultured programming languages might call a symbol table.

(The reason this must be done at AST-building time, not during lexing, is because names with spaces that *are* Shakespeare characters need to be treated very differently than multi-word phrases that also contain spaces. Because there are a finite number of possible names, one could conceivably copy-paste all of `allchars.txt` into the lexer, but that would render the file pretty much unreadable.)

The program will then use `FileUtil.addFromCsv` to create a map of **valences**, that is, whether a noun/adjective is positive or negative. This is drawn mostly from the AFINN database, as well as the extra words in `bonus.csv`. (Those are mainly words used in the original documentation example programs, but there are some of my own addition, too.) Any words not in these CSVs will be treated as positively valenced (with a warning printed.)

At last, the program will recursively build the AST of each Act, Scene, and Line, and return a `ast.Play` record containing it all.




## Locations
### RomanNumeral
SPL programs do not use integers; instead, they use Roman numerals. Parsing them into numbers is non-trivial, but luckily, someone already made a Java library to solve that problem. However, it's not very fast, and the same numeral is typically referenced multiple times during AST building. To minimize the amount of repeated work, I created `RomanNumeral.java` to call the formatter once per instance, at construction.

### Locator
Even with this optimization, Roman numerals are still slow. To fix that, once the interpreter gets underway, all locations are converted into Longs. Each location has four numbers: Act, Scene, Line, and Statement number. (That is, the four elements of `ast.dramatic_structure`.) Since the largest valid Roman numeral is 3999, a location can be conceptualized as a four-digit base-4000 number. This has to be a long, rather than an int, because it's too large to store in 32 bits.

Locator is a collection of utility functions that make this conversion as easy as possible. They mostly avoid calling one another, because I wanted the conversion to be as fast as possible, since these functions are called a *lot* during runtime. T




## Interpretation
### Actors, Players, and Stage Crew
Players have already been discussed: these are Shakespeare characters. (I couldn't use `Character` because it conflicts with the base `java.lang.Character` class. After vacillating for far too long, I landed on `Player` as the next-best choice.) However, `Player.java` is actually a child subclass of `Actor.java`, which represents a Deque\<Long\>. I use Long rather than Integer because some Actors—namely StageCrew—store locations rather than integer values. I could have parameterized Actor, but it's nice to be able to store larger values in Player, too. Although this uses more memory, anyone who writes enough SPL code to get an OutOfMemoryError probably deserves it.

The other subclass of Actor is StageCrew, which consists of Actors who are always onstage. Two instances are accessible statically, AUTHOR and GREEK_CHORUS. The former is the call/return value stack, and the latter is a stack of arguments.

The primary difference between these two subclasses, besides the semantic use, is that Player also has a current value (`_current`), which is not part of their stack until pushed. This may seem frustrating, but it's simply part of the genius of the original SPL documentation, for which I can, regrettably, take no credit.

### Stage
`Stage.java` is a class responsible for keeping track of who's onstage and when, as well as managing the arguments of a current function. At initialization, it creates an ensemble of length 16, which holds the possible arguments. (Attempting to call a function with more than 16 arguments will throw an exception during AST construction.)

### Interpreter
`Interpreter.java` takes a Play and executes it, starting with Act I, Scene I, Line I, Statement I. Every statement will push the next statement onto the Author; in most cases, this is simply the next statement, linearly, as provided by the play. A GOTO will, of course, push its value instead. The final statement of the play will push -1 instead, which tells the program to stop execution.

A special case is a return statement, which comes in two flavors: a curtain call and an exit-pursued statement. These are both stage directions. The former is equivalent to returning nothing, while the latter evaluates its expression and pushes that onto the Author, to be popped later. When `interpretDirection` is called on either of these, it will return `true`, indicating that a return statement has been reached and ending `interpretUntilReturn`

The other special case are procedure/function calls: they push the location of the function to the Author, then immediately interpret until a return statement is reached. A function call expression will then evaluate to the top value of Author (the return value of the function.) These present two possible dangers to the unwary programmer:

1. If you use a curtain call when you meant to return a value, you will get an unexpected result, likely an InvalidElementException or an EmptyStackException.
2. If you never return, your program will execute until it reaches its final statement and end early without jumping back to the start.




## Exception Handling
SPL is more about artistry than "accuracy" in the traditional and limiting sense. Nonetheless, it does still operate on a computer, and therefore can encounter errors. These are represented by the following custom Java exceptions, all of which are unchecked.

### AstException
`AstException` is a general-purpose class for a variety of errors in abstract syntax tree construction, mainly to do with parsing.

### InterpretationException
`InterpretationException` is a general-purpose class for a variety of runtime errors, mainly to do with parsing.

### InvalidElementException
`InvalidElementException` is used when an unexpected value is found, primarily during AST construction, since ANTLR4 contexts are not sealed classes.

### StagingException
`StagingException` is used during runtime when the stage has an unexpected number of actors on it, when actors speak from offstage, and the like.




## SPL Documentation
The majority of the language is in the original documentation (linked above), but as the title implies, I have made one significant change: adding functions. The interpretation side of these has already been discussed, but how do you write them? I’m glad you ask.

### Procedure Calls and Curtain Calls
Procedure calls are very similar to GOTO statements, but the location is preceded by the order “Get thee to” instead of “Let us return to” or its alternatives. “Thee” may be replaced by any second-person pronoun.

To return from a procedure, write the stage direction, “[CURTAINS]” (not case-sensitive.)

### Function Expressions and Calling with Arguments
A function expression can be used anywhere a variable name, integer literal, or arithmetic expression can, and can be nested inside them. They take the form of the phrase “the spawn of” followed by a location as you would provide for procedure/curtain calls.

To return from a function call, write the stage direction “[Exit, pursued by {return value}]”, where {return value} can be an arbitrary expression, including another function call.

### Pushing Arguments
Just as in other programming languages, **Shakespeare: Beyond Canon** provides the option for function arguments. Rather than declaring the arguments in the function call itself, as a plebeian would, it instead takes the more sophisticated approach of pushing the arguments ahead of time. To do this, a character must say, “Let us send forth {argument}”, where {argument} can be an arbitrary expression. As in GOTO statements, “Let us” may be replaced by “We shall” or “We must”.

When the interpreter encounters this statement, it will evaluate the expression immediately and push the value onto the GREEK_CHORUS stack.

### Calling with Arguments
Procedures calls and function expressions may both contain arguments. To do this, add “and {integer literal}” as follows:

* Procedure Calls: Directly after “Get thee” and before “to”
* Function Expressions: At the end of the expression, after “Act N” or “Scene N”.




## Example Programs
This project has several example programs written in Shakespeare, which can be divided into three categories. All of them can be found in `src/main/resources`. They’re all relatively simple, because writing anything complex in Shakespeare Lang is nearly as painful as writing assembly code manually.

### Canon Programs
These are the two programs included in the original documentation, linked above. Both included bugs, which I fixed.

* [`hello.spl`](src/main/resources/hello.spl): This program prints out “HELLO WORLD”
* [`primes.spl`](src/main/resources/primes.spl): This program takes a number as input and outputs all the prime numbers less than or equal to it.

### Toy Programs
These do nothing interesting, and serve only to test that various parts of the interpreter work. They are the programs whose titles include `toy`.

* [`get-thee-toy.spl`](src/main/resources/get-thee-toy.spl): This program prints out “A”.
* [`spawn-toy.spl`](src/main/resources/spawn-toy.spl): This program prints out the number 16.
* [`rev-print-toy.spl`](src/main/resources/rev-print-toy.spl): This program takes in two numbers and prints them out in reverse order.


### Programs: Beyond Canon
These programs are more complicated than the toy programs, and demonstrate new features of the expanded language.

* [`or.spl`](src/main/resources/or.spl): This program takes two numbers, each either 0 or 1, and outputs the result of putting them through an OR gate. It is written extremely inefficiently on purpose, to maximize the number of function calls.
* [`factorial.spl`](src/main/resources/factorial.spl): This program takes a number and prints its factorial, calculated (semi-)recursively.
* [`even-test.spl`](src/main/resources/even-test.spl): This program takes a number and prints out “Y” if it’s even, or “N” if it’s odd. It is mutually (semi-)recursive.
