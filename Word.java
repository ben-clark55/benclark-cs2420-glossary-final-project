package comprehensive;

import java.util.ArrayList;

/**
 * This class represents a word with a sorted list of definitions.
 * 
 * This list resorts after any definition is added.
 */
public class Word implements Comparable<Word> {
    public String definedWord;
    private SortedArrayList definitionList;
    private int definitionCount;

    /**
     * This class represents one definition of a Word. 
     * It contains a part of speech and a text-definition.
     */
    public class Definition implements Comparable<Definition> {
        private String partOfSpeech;
        private String def;

        /**
         * Creates a new Definition object with the given part of speech and definition.
         */
        private Definition(String partOfSpeech, String fullDefinition) {
            this.partOfSpeech = partOfSpeech;
            this.def = fullDefinition;
        }

        @Override 
        public int compareTo(Definition d) {
            if (!this.partOfSpeech.equals(d.partOfSpeech)) {
                return this.partOfSpeech.compareTo(d.partOfSpeech);
            }

            return this.def.compareTo(d.def);
        }
    }
	
    /**
     * Creates a new Word object with no definitions.
     * 
     * @param definedWord - the word this object represents
     */
    public Word(String definedWord) {
        this.definedWord = definedWord;
        definitionList = new SortedArrayList();
        definitionCount = 0;
    }

    /**
     * Adds a new definition to this word object.
     * 
     * @param partOfSpeech - the part of speech the word is in this definition
     * @param definition - the definition
     * @return true if a new definition was added, false if this exact definition already existed
     */
    public boolean addDefinition(String partOfSpeech, String definition) {
        Definition newDef = new Definition(partOfSpeech, definition);
        if(definitionList.insert(newDef)){
        	definitionCount++;
            return true;
        }
        return false;
    }

    /**
     * Removes the definition at the given index of the sorted backing array.
     * 
     * @param index - index of the definition to be deleted.
     * @return an int based on what part of speech was removed.
     */
    public int removeDefinition(int index) {
    	String returned = definitionList.get(index).partOfSpeech;
        definitionList.remove(index);
        definitionCount--;
        
        switch(returned) {
        case "adj":
            return 0;
        case "adv":
            return 1;
        case "conj":
            return 2;
        case "interj":
            return 3;
        case "noun":
            return 4;
        case "prep":
            return 5;
        case "pron":
            return 6;
        case "verb":
            return 7;
        default:
        	return 0;
    }
    }
    
    /**
     * Updates the definition at the given index of the sorted backing array by removing the original 
     * and then adding a new one with the same part of speech.
     * 
     * @param index - index of the definition to be updated.
     * @param newDef - the new definition for the word.
     */
    public void updateDefinition(int index, String newDef) {
    	Definition def = definitionList.get(index);
    	String savedPOS = def.partOfSpeech;
    	removeDefinition(index);
    	addDefinition(savedPOS, newDef);
    }
    
    /**
     * Returns the amount of definitions this word has stored.
     */
    public int getDefCount() {
    	return definitionCount;
    }

    /**
     * Condenses all the definitions of this word into an ArrayList of Strings.
     * 
     * Formatting example:
     * 
     * "noun.     a parallel or closely similar case especially when serving as a precedent or model"
     */
    public ArrayList<String> toDefinitionArray() {
        ArrayList<String> returned = new ArrayList<String>();
        for (int i = 0; i < definitionList.size(); i++) {
            returned.add(definitionList.get(i).partOfSpeech + ".     " + definitionList.get(i).def);
        }
        return returned;
    }
    
    /**
     * Condenses all the definitions of this word into an ArrayList of Strings.
     * 
     * Formatting example:
     * 
     * "example::noun::a parallel or closely similar case especially when serving as a precedent or model"
     */
    public ArrayList<String> toExportArray() {
        ArrayList<String> returned = new ArrayList<String>();
        for (int i = 0; i < definitionList.size(); i++) {
            returned.add(definedWord + "::" + definitionList.get(i).partOfSpeech + "::" + definitionList.get(i).def);
        }
        return returned;
    }

    /**
     * Returns all of the parts of speech that this word can be in the form of an ArrayList of Strings
     * 
     * Example:
     * 
     * {"noun", "pronoun", "verb"}
     */
    public ArrayList<String> toPartsOfSpeechArray() {
        ArrayList<String> returned = new ArrayList<String>();
        for (int i = 0; i < definitionList.size(); i++) {
        	if (!returned.contains(definitionList.get(i).partOfSpeech)) {
                returned.add(definitionList.get(i).partOfSpeech);
        	}
        }
        return returned;
    }

	@Override
	/**
	 * Compares two word definitions lexicographically
	 */
	public int compareTo(Word o) {
		return this.definedWord.compareTo(o.definedWord);
	}
}
