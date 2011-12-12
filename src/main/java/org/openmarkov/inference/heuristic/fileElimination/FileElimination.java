/*
* Copyright 2011 CISIAD, UNED, Spain
*
* Licensed under the European Union Public Licence, version 1.1 (EUPL)
*
* Unless required by applicable law, this code is distributed
* on an "AS IS" basis, WITHOUT WARRANTIES OF ANY KIND.
*/

package org.openmarkov.inference.heuristic.fileElimination;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.event.UndoableEditEvent;

import org.apache.log4j.Logger;
import org.openmarkov.core.action.PNUndoableEditEvent;
import org.openmarkov.core.inference.heuristic.EliminationHeuristic;
import org.openmarkov.core.model.network.ProbNet;
import org.openmarkov.core.model.network.Variable;


/** This heuristic reads a list of variable names from a file.
 * @author manuel
 * @author fjdiez
 * @version 1.0
 * @since OpenMarkov 1.0 */
public class FileElimination extends EliminationHeuristic {

	// Attributes
	protected ArrayList<Variable> fileVariables;
	
	protected int nextVariable;
	
	// Constructor
	/** @param probNet <code>ProbNet</code>
	 * @param variablesToEliminate <code>ArrayList</code> of 
	 *   <code>Variable</code>
	 * @param fileName = path + file name. <code>String</code> */
	public FileElimination(ProbNet probNet, 
			ArrayList<Variable> variablesToEliminate, String fileName) {
		super(probNet, variablesToEliminate);
		fileVariables = 
			variablesToEliminate = 
				readEliminationOrder(fileName, variablesToEliminate);
		nextVariable = 0;
	}
	
	// Methods
	@Override
	/** @return The <code>Variable</code> that the heuristic suggest to 
	 *   eliminate */
	public Variable getVariableToDelete() {
		if (fileVariables.size() == 0) {
			return null;
		}
		return fileVariables.get(nextVariable);
	}

	/** Reads from a file a set of variables names
	 * @param fileName <code>String</code>
	 * @param variables <code>ArrayList</code> of 
	 *   <code>? extends Variable</code>
	 * @return An ordered <code>ArrayList</code> of variables taken from
	 *   <code>variables</code> corresponding to the given names */
	public static ArrayList<Variable> readEliminationOrder(
			String fileName, ArrayList<? extends Variable> variables) {
		
		String fullFileName = fileName.replace("elv", "hugin");
		
		ArrayList<String> names = new ArrayList<String>();
		String line;
		// Reads the file
	    try {
		    BufferedReader in = 
		    	new BufferedReader(new FileReader(new File(fullFileName)));
	
	        while ((line = in.readLine()) != null) {
	            names.add(line);
	        }
	        in.close();
		} catch (IOException ioException) {
		    Logger.getLogger (FileElimination.class).fatal(ioException);
		}

		ArrayList<Variable> orderedVariables = new ArrayList<Variable>();
		
		for(String name : names) {
			for (Variable variable : variables) {
				if (name.contains(variable.getName())) {
					orderedVariables.add(variable);
					break;
				}
			}
		}
		
		return orderedVariables;
	}

	public void undoableEditWillHappen(PNUndoableEditEvent e) {
	}

	public void undoableEditHappened(UndoableEditEvent e) {
		Variable variableToEliminate = getVariableToDelete();
		fileVariables.remove(variableToEliminate);
	}

	public void undoEditHappened(PNUndoableEditEvent event) {
		// TODO Auto-generated method stub
		
	}


}
