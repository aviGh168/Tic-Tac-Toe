import java.io.Serializable;

public enum Player implements Serializable { X, O, TIE}
/*
I don't have a blank player because now when I check for the winner I can just see if one of the spaces
 is not null which is easier than checking if it's X or O
*/