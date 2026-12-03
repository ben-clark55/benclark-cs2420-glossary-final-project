package comprehensive;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Scanner;

public class Main {
    static BalancedBST<Word> backingTree;
	static int wordCount;
	static int definitionCount;
	static int[] partsOfSpeech;
	/*
	 * slots in the partsOfSpeech array
	 * 
	 * 0 - adj
	 * 1 - adv
	 * 2 - conj
	 * 3 - interj
	 * 4 - noun 
	 * 5 - prep
	 * 6 - pron
	 * 7 - verb
	 */

	/**
	 * Entry point for the glossary application. Reads the glossary file named in the
	 * first command-line argument, builds the glossary, and then repeatedly prompts the
	 * user for console input until they choose to exit.
	 *
	 * @param args - command-line arguments; args[0] is the path of the glossary file
	 */
	public static void main(String[] args) {
		partsOfSpeech = new int[] { 0, 0, 0, 0, 0, 0, 0, 0 };
		wordCount = 0;
		definitionCount = 0;
		backingTree = new BalancedBST<Word>();
		boolean running = true;
		// Get file and convert to glossary.
        String path = args[0];

        try (BufferedReader fileReader = new BufferedReader(new FileReader(path))) {
            String str;

            while ((str = fileReader.readLine()) != null) {
            	String[] tempDef = str.split("::");
                boolean added;
                if (backingTree.contains(new Word(tempDef[0]))) {

                    Word current = backingTree.get(new Word(tempDef[0]));
                    added = current.addDefinition(tempDef[1], tempDef[2]);

                } else {
                    Word current = new Word(tempDef[0]);
                    backingTree.add(current);
                    added = current.addDefinition(tempDef[1], tempDef[2]);
                    wordCount++;
                }

                if(added) {
                    definitionCount++;
                  switch(tempDef[1]) {
                    case "adj":
                        partsOfSpeech[0] ++;
                        break;
                    case "adv":
                        partsOfSpeech[1] ++;
                        break;
                    case "conj":
                        partsOfSpeech[2] ++;
                        break;
                    case "interj":
                        partsOfSpeech[3] ++;
                        break;
                    case "noun":
                        partsOfSpeech[4] ++;
                        break;
                    case "prep":
                        partsOfSpeech[5] ++;
                        break;
                    case "pron":
                        partsOfSpeech[6] ++;
                        break;
                    case "verb":
                        partsOfSpeech[7] ++;
                        break;
                    default:
                  }
                }
            }
        } catch (IOException e) {
            System.out.println("File could not be found.");
        }

		// Main logic loop
        while (running) {
        	String input = getConsoleInput("Main menu\r\n"
        			+ "1.  Get metadata\r\n"
        			+ "2.  Get words in range\r\n"
        			+ "3.  Get word\r\n"
        			+ "4.  Get first word\r\n"
        			+ "5.  Get last word\r\n"
        			+ "6.  Get parts of speech\r\n"
        			+ "7.  Update definition\r\n"
        			+ "8.  Delete definition\r\n"
        			+ "9.  Add new definition\r\n"
        			+ "10.  Save dictionary\r\n"
        			+ "11.  Quit\r\n"
        			+ "\r\n"
        			+ "Select an option");
        	
        	switch (input) {
        		case "1":
        			getMetadata();
        			break;
        		case "2":
        			getWordsInRange();
        			break;
        		case "3":
        			getWord();
        			break;
        		case "4":
        			getFirstWord();
        			break;
        		case "5":
        			getLastWord();
        			break;
        		case "6":
        			getPartsOfSpeech();
        			break;
        		case "7":
        			updateDefinition();
        			break;
        		case "8":
        			deleteDefinition();
        			break;
        		case "9":
        			addNewDefinition();
        			break;
        		case "10":
        			saveDictionary();
        			break;
        		case "11":
        			running = false;
        			break;
        		default:
                    System.out.println("Invalid Selection");
                    continue;
        	}
        }
	}

	/**
	 * Reports these statistics for the glossary: the total number of words, the
	 * total number of definitions, the average number of definitions per word (with
	 * three digits to the right of the decimal point), the number of parts of
	 * speech used, the first word (if ordered lexicographically), the last word (if
	 * ordered lexicographically) — in that order, one statistic per line.
	 * 
	 */
	private static void getMetadata() {
		System.out.println("\nTotal number of words: " + wordCount);
		System.out.println("Total number of definitions: " + definitionCount);
		if(wordCount >0) {
			System.out.println("Average number of definitions per word: " + (String.format("%.3f", ((double) definitionCount) / ((double) wordCount))));
		} else {
			System.out.println("Average number of definitions per word: 0.00");
		}
		int posUsed = 0;
		for (int value : partsOfSpeech) {
			if (value > 0) {
				posUsed++;
			}
		}
		System.out.println("Parts of speech used: " + posUsed);
		if (wordCount > 0) {
			System.out.println("First word: " + backingTree.min().definedWord);
			System.out.println("Last word: " + backingTree.max().definedWord + "\n");
		} else {
			System.out.println("First word:");
			System.out.println("Last word:");
		}
	}

	/**
	 * Gets the ordered list of words between a given starting word and a given
	 * ending word (inclusive), if ordered lexicographically.
	 */
	private static void getWordsInRange() {
        String lowBound = getConsoleInput("Starting word");
        String highBound = getConsoleInput("Ending word");
        System.out.println("\n");
        
        ArrayList<Word> rangeWords = new ArrayList<Word>();
        backingTree.getWordsInRange(rangeWords, new Word(lowBound), new Word(highBound));
        
        for (Word word : rangeWords) {
            System.out.println(word.definedWord);
        }
        System.out.println("\n");
	}

	/**
	 * Gets all entries for a given word, showing each definition and corresponding
	 * part of speech.
	 */
	private static void getWord() {
        String inputWord = getConsoleInput("Select a word");
        
        if(!backingTree.contains(new Word(inputWord))) {
        	System.out.println("\nInvalid word\n");
        	return;
        }
      
        ArrayList<String> definitionArray = backingTree.get(new Word(inputWord)).toDefinitionArray();
        System.out.println("\n" + inputWord);
        for (String line : definitionArray) {
            System.out.println("     " + line);
        }
        System.out.println("\n");

	}

	/**
	 * Gets all entries for the first word (if ordered lexicographically).
	 */
	private static void getFirstWord() {
		Word firstWord = backingTree.min();
		ArrayList<String> definitionArray = backingTree.get(firstWord).toDefinitionArray();
        System.out.println("\n" + firstWord.definedWord);
        for (String line : definitionArray) {
            System.out.println("     " + line);
        }
        System.out.println("\n");
	}

	/**
	 * Gets all entries for the last word (if ordered lexicographically).
	 */
	private static void getLastWord() {
		Word lastWord = backingTree.max();
		ArrayList<String> definitionArray = backingTree.get(lastWord).toDefinitionArray();
        System.out.println("\n" + lastWord.definedWord);
        for (String line : definitionArray) {
            System.out.println("     " + line);
        }
        System.out.println("\n");
	}

	/**
	 * Gets all parts of speech for a given word.
	 */
	private static void getPartsOfSpeech() {
		String inputWord = getConsoleInput("Select a word");
		
		 if(!backingTree.contains(new Word(inputWord))) {
	        	System.out.println("\nInvalid word\n");
	        	return;
	        }
        
        ArrayList<String> posArray = backingTree.get(new Word(inputWord)).toPartsOfSpeechArray();
        System.out.println("\n" + inputWord);
        for (String line : posArray) {
            System.out.println("     " + line);
        }
        System.out.println("\n");
	}

	/**
	 * Updates a definition for a given word, selecting from all definitions for the
	 * word.
	 */
	private static void updateDefinition() {
		String inputWord = getConsoleInput("Select a word");
		
		 if(!backingTree.contains(new Word(inputWord))) {
	        	System.out.println("\nInvalid word\n");
	        	return;
	        }
        
        ArrayList<String> definitionArray = backingTree.get(new Word(inputWord)).toDefinitionArray();
        System.out.println("\n" + inputWord);
        int i = 1;
        for (String line : definitionArray) {
            System.out.println("     " + i + ". " + line);
            i++;
        }
        System.out.println("     " + i + ". Back to main menu\n");
        int inputInt = 0;
        
        boolean validInput = false;
        while (!validInput) {
	        try {
		        inputInt = Integer.parseInt(getConsoleInput("Select a definition to update"));
	        	if(inputInt > definitionArray.size() || inputInt - 1 < 0) {
	        		System.out.println("Invalid selection");
	        		continue;
	        	} else {
	        		validInput = true;
	        	}
	        } catch (NumberFormatException e) {
	        	System.out.println("Invalid selection");
	        	continue;
	        }
        }
	        
        if (inputInt == i) {
        	System.out.println("\n");
        	return;
        } else {
        	int definitionIndex = inputInt - 1;
        	Word word = backingTree.get(new Word(inputWord));
        	
        	
	        String newDef = getConsoleInput("Type a new definition");
	        	
        	if(definitionIndex > definitionArray.size()) {
        		System.out.println("Invalid selection");
        	}
        	word.updateDefinition(definitionIndex, newDef);
        	
        	System.out.println("\nDefinition updated\n");
        }
        
	}

	/**
	 * Deletes a definition for a given word, selecting from all definitions for the
	 * word. If the deletion results in no definitions for a word, it is deleted
	 * from the glossary.
	 */
	private static void deleteDefinition() {
		String inputWord = getConsoleInput("Select a word");
		
		if(!backingTree.contains(new Word(inputWord))) {
	        System.out.println("\nInvalid word\n");
	       	return;
	    }
        
        ArrayList<String> definitionArray = backingTree.get(new Word(inputWord)).toDefinitionArray();
        System.out.println("\n" + inputWord);
        int i = 1;
        for (String line : definitionArray) {
            System.out.println("     " + i + ". " + line);
            i++;
        }
        System.out.println("     " + i + ". Back to main menu\n");
        
        int inputInt = 0;
        
        boolean validInput = false;
        while (!validInput) {
	        try {
		        inputInt = Integer.parseInt(getConsoleInput("Select a definition to delete"));
	        	if(inputInt > definitionArray.size() || inputInt - 1 < 0) {
	        		System.out.println("Invalid selection");
	        		continue;
	        	} else {
	        		validInput = true;
	        	}
	        } catch (NumberFormatException e) {
	        	System.out.println("Invalid selection");
	        	continue;
	        }
        }
        
        if (inputInt == i) {
        	System.out.println("\n");
        	return;
        } else {
        	int definitionIndex = inputInt - 1;
        	Word word = backingTree.get(new Word(inputWord));
        	
        	
        	
        	int removed = word.removeDefinition(definitionIndex);
        	partsOfSpeech[removed]--;
        	definitionCount --;
            System.out.println("\nDefinition removed\n");
            
        	if (word.getDefCount() == 0) {
        		backingTree.remove(new Word(inputWord));
        		wordCount--;
                System.out.println("\nWord removed\n");
        	}
        }
        
        
        //if remove last definition, delete the word entirely
	}
	
	/**
	 * Adds a new definition for a given word.
	 */
	private static void addNewDefinition() {
		String inputWord = getConsoleInput("Select a word");
       
        if(!backingTree.contains(new Word(inputWord))) {
        	backingTree.add(new Word(inputWord));
        	wordCount ++;
        }
        
        ArrayList<String> validPOS = new ArrayList<String>(
        		Arrays.asList(new String[]{"noun", "verb", "adj", "adv", "pron", "prep", "conj", "interj"})
        		);
        String inputPOS = getConsoleInput("Valid parts of speech [noun, verb, adj, adv, pron, prep, conj, interj]"
        		+ "\nType a valid part of speech");
        while (!(validPOS.contains(inputPOS))) {
            inputPOS = getConsoleInput("\nInvalid selection \nType a valid part of speech");
        }
        
        String inputDef = getConsoleInput("Type a new definition");
        System.out.println("\n");
        
        Word word = backingTree.get(new Word(inputWord));
        if(word.addDefinition(inputPOS, inputDef)) {
        	definitionCount++;
        	 switch(inputPOS) {
 	        case "adj":
 	            partsOfSpeech[0] ++;
 	            break;
 	        case "adv":
 	            partsOfSpeech[1] ++;
 	            break;
 	        case "conj":
 	            partsOfSpeech[2] ++;
 	            break;
 	        case "interj":
 	            partsOfSpeech[3] ++;
 	            break;
 	        case "noun":
 	            partsOfSpeech[4] ++;
 	            break;
 	        case "prep":
 	            partsOfSpeech[5] ++;
 	            break;
 	        case "pron":
 	            partsOfSpeech[6] ++;
 	            break;
 	        case "verb":
 	            partsOfSpeech[7] ++;
 	            break;
 	        default:
         }
        	System.out.println("\nSuccessfully added!\n");
        }else {
        	System.out.println("\nThat definition already exists\n");
        }
        
        
	}
	
	/**
	 * Saves the glossary (with any updates) to file, the file path and name of which is given by the user.
	 * @throws IOException 
	 */
	private static void saveDictionary(){		
		//check if path is valid
		String inputFile = null;
		BufferedWriter writer = null;
		boolean validFile = false;
		while (!validFile) {
			try {
				inputFile = getConsoleInput("Type a filename with path");
				writer = new BufferedWriter(new FileWriter(inputFile, true));
				validFile = true;
			} catch (IOException e){
				System.out.println("File not found");
				continue;
			}
		}
		try {
			ArrayList<Word> wordList = backingTree.toArrayList();
			for (Word word : wordList) {
				ArrayList<String> definitionList = word.toExportArray();
				for (String def : definitionList) {
					writer.write(def + "\n");
				}
			}
			
			writer.close();
		} catch (IOException e) {
			
		}
		
		System.out.println("\nSuccessfully saved dictionary to " + inputFile + "\n");
		
		
	}
	
	/**
	 * Prompts the user and reads one line of input from the console.
	 *
	 * @param prompt - the message displayed to the user before reading input
	 * @return the line the user entered
	 */
	static String getConsoleInput(String prompt) {
		   System.out.print(prompt + ": ");
		   return new Scanner(System.in).nextLine();
		} 

}
