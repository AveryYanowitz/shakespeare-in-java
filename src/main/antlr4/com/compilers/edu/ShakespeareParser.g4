parser grammar ShakespeareParser;

options {
	tokenVocab=ShakespeareLexer;
}

@header {
    import java.util.Set;
    import com.compilers.edu.util.FileToString;
}
@members { 
    FileToString fts = new FileToString("allchars.txt");
    Set<String> validNames = fts.getLineSetOrNone();
}

program: GOTO;

/* {
    if (validNames.contains(getText())) {
        setType(NAME);
    }}
*/