/*******************************************************************************
 * Copyright (c) 2016, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Christoph Läubrich - make static, remove warnings
 *******************************************************************************/
package org.eclipse.chemclipse.chromatogram.xxd.filter.supplier.baselinesubtract.processor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

import org.eclipse.chemclipse.model.baseline.IBaselineModel;
import org.eclipse.chemclipse.model.core.IChromatogram;
import org.eclipse.chemclipse.model.core.IScan;
import org.eclipse.chemclipse.model.selection.IChromatogramSelection;

public class BaselineSubtractProcessor {

	/**
	 * Removes the baseline from the given chromatogram selection.
	 * 
	 * @param chromatogramSelection
	 */
	public static void removeBaseline(IChromatogramSelection chromatogramSelection) {

		IChromatogram chromatogram = chromatogramSelection.getChromatogram();
		int startScan = chromatogram.getScanNumber(chromatogramSelection.getStartRetentionTime());
		int stopScan = chromatogram.getScanNumber(chromatogramSelection.getStopRetentionTime());
		/*
		 * Get the total ion signals.
		 */
		IBaselineModel baselineModel = chromatogram.getBaselineModel();
		List<Integer> scansToRemove = new ArrayList<>();
		for(int i = startScan; i <= stopScan; i++) {
			IScan scan = chromatogram.getScan(i);
			int retentionTime = scan.getRetentionTime();
			float backgroundSignal = baselineModel.getBackground(retentionTime);
			if(Float.isNaN(backgroundSignal)) {
				continue;
			}
			float adjustedSignal = scan.getTotalSignal() - backgroundSignal;
			if(adjustedSignal > 0) {
				scan.adjustTotalSignal(adjustedSignal);
			} else {
				scansToRemove.add(i);
			}
		}
		/*
		 * Remove scans and the baseline.
		 */
		if(!scansToRemove.isEmpty()) {
			/*
			 * Removing the scans one by one is O(n^2), as each removal shifts the list.
			 * Trace chromatograms (e.g. MS/MS) often contain a lot of empty scans.
			 */
			Set<IScan> scansRemove = Collections.newSetFromMap(new IdentityHashMap<>());
			for(int i : scansToRemove) {
				scansRemove.add(chromatogram.getScan(i));
			}
			chromatogram.getScans().removeIf(scansRemove::contains);
		}
		/*
		 * Reset the chromatogram selection if scans are removed.
		 */
		if(!scansToRemove.isEmpty()) {
			chromatogramSelection.reset(false);
		}
		/*
		 * Recalculate chromatogram values.
		 */
		chromatogram.recalculateScanNumbers();
		chromatogram.getPeaks().clear();
		baselineModel.removeBaseline();
	}
}