/*******************************************************************************
 * Copyright (c) 2014, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.ux.extension.xxd.ui.parts;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.chemclipse.model.selection.IChromatogramSelection;
import org.eclipse.chemclipse.msd.model.core.IStandaloneMassSpectrum;
import org.eclipse.chemclipse.support.events.IChemClipseEvents;
import org.eclipse.chemclipse.support.history.IEditHistory;
import org.eclipse.chemclipse.ux.extension.ui.parts.AbstractPart;
import org.eclipse.chemclipse.ux.extension.ui.support.DataUpdateSupport;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.swt.ExtendedEditHistoryUI;
import org.eclipse.e4.ui.di.Focus;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import jakarta.inject.Inject;

public class EditHistoryPart extends AbstractPart<ExtendedEditHistoryUI> {

	private static final String TOPIC = IChemClipseEvents.TOPIC_EDIT_HISTORY_UPDATE;

	@Inject
	public EditHistoryPart(Composite parent) {

		super(parent, TOPIC, Activator.getDefault().getDataUpdateSupport());
	}

	@Override
	protected ExtendedEditHistoryUI createControl(Composite parent) {

		return new ExtendedEditHistoryUI(parent, SWT.NONE);
	}

	/**
	 * Events are dropped while the part is hidden. Replay the newest stored
	 * event that this part can display, so a history edited in the meantime
	 * is shown when the part comes to the front.
	 */
	@Override
	@Focus
	public void setFocus() {

		ExtendedEditHistoryUI control = getControl();
		if(control == null || control.isDisposed()) {
			return;
		}

		DataUpdateSupport dataUpdateSupport = Activator.getDefault().getDataUpdateSupport();
		List<String> topics = dataUpdateSupport.getTopics();
		Set<String> replayedTopics = new HashSet<>();
		for(int i = topics.size() - 1; i >= 0; i--) {
			String topic = topics.get(i);
			if(isUpdateTopic(topic) && replayedTopics.add(topic)) {
				if(updateData(dataUpdateSupport.getUpdates(topic), topic)) {
					return;
				}
			}
		}
	}

	@Override
	protected boolean updateData(List<Object> objects, String topic) {

		if(objects.size() == 1) {
			Object object = objects.get(0);

			if(isEditHistoryTopic(topic)) {
				if(object instanceof IEditHistory editHistory) {
					getControl().setInput(editHistory);
					return true;
				}
			} else if(isChromatogramTopic(topic)) {
				if(object instanceof IChromatogramSelection chromatogramSelection) {
					getControl().setInput(chromatogramSelection.getChromatogram().getEditHistory());
					return true;
				}
			} else if(isMassSpectrumTopic(topic)) {
				if(object instanceof IStandaloneMassSpectrum standaloneMassSpectrum) {
					getControl().setInput(standaloneMassSpectrum.getEditHistory());
					return true;
				}
			}
		}

		return false;
	}

	@Override
	protected boolean isUpdateTopic(String topic) {

		return isEditHistoryTopic(topic) || isChromatogramTopic(topic) || isMassSpectrumTopic(topic);
	}

	private boolean isEditHistoryTopic(String topic) {

		return TOPIC.equals(topic);
	}

	private boolean isChromatogramTopic(String topic) {

		return IChemClipseEvents.TOPIC_CHROMATOGRAM_XXD_UPDATE_SELECTION.equals(topic);
	}

	private boolean isMassSpectrumTopic(String topic) {

		return IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION.equals(topic) //
				|| IChemClipseEvents.TOPIC_MASS_SPECTRUM_UPDATE_SELECTION.equals(topic);
	}
}
