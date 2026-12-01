/*******************************************************************************
 * Copyright (c) 2013, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.msd.model.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class AbstractIonTransitionGroup implements IIonTransitionGroup {

	/**
	 * Renew the serialVersionUID any time you have changed some fields or
	 * methods.
	 */
	private static final long serialVersionUID = -1011943566574470391L;
	private List<IIonTransition> ionTransitions;
	/*
	 * Lookup index to avoid linear scans when reading large MS/MS files.
	 * The list stays the master, the index is verified on each hit.
	 */
	private transient Map<IIonTransition, IIonTransition> ionTransitionIndex;

	protected AbstractIonTransitionGroup() {

		ionTransitions = new ArrayList<>();
	}

	@Override
	public void add(IIonTransition ionTransition) {

		ionTransitions.add(ionTransition);
		getIndex().putIfAbsent(ionTransition, ionTransition);
	}

	@Override
	public void remove(IIonTransition ionTransition) {

		ionTransitions.remove(ionTransition);
		getIndex().clear();
	}

	@Override
	public boolean contains(IIonTransition ionTransition) {

		return get(ionTransition) != null;
	}

	@Override
	public IIonTransition get(int index) {

		if(size() > index) {
			return ionTransitions.get(index);
		} else {
			return null;
		}
	}

	@Override
	public IIonTransition get(IIonTransition ionTransition) {

		IIonTransition indexed = getIndex().get(ionTransition);
		if(indexed != null && indexed.equals(ionTransition)) {
			return indexed;
		}
		/*
		 * Fallback, e.g. if the list has been modified externally.
		 */
		int index = ionTransitions.indexOf(ionTransition);
		if(index >= 0) {
			IIonTransition existing = ionTransitions.get(index);
			getIndex().put(existing, existing);
			return existing;
		} else {
			return null;
		}
	}

	@Override
	public List<IIonTransition> getIonTransitions() {

		return ionTransitions;
	}

	@Override
	public int size() {

		return ionTransitions.size();
	}

	private Map<IIonTransition, IIonTransition> getIndex() {

		if(ionTransitionIndex == null) {
			ionTransitionIndex = new HashMap<>();
		}
		return ionTransitionIndex;
	}
}
