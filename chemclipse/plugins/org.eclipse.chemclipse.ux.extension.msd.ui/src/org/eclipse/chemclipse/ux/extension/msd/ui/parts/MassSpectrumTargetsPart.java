/*******************************************************************************
 * Copyright (c) 2017, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - adapted for MALDI
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.msd.ui.parts;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.eclipse.chemclipse.model.core.ITargetSupplier;
import org.eclipse.chemclipse.support.events.IChemClipseEvents;
import org.eclipse.chemclipse.ux.extension.msd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.msd.ui.swt.ExtendedMassSpectrumTargetsUI;
import org.eclipse.chemclipse.ux.extension.ui.parts.AbstractPart;
import org.eclipse.chemclipse.ux.extension.ui.support.DataUpdateSupport;
import org.eclipse.e4.ui.di.Focus;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import jakarta.inject.Inject;

public class MassSpectrumTargetsPart extends AbstractPart<ExtendedMassSpectrumTargetsUI> {

	private static final String TOPIC = IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION;

	@Inject
	public MassSpectrumTargetsPart(Composite parent) {

		super(parent, TOPIC, Activator.getDefault().getDataUpdateSupport());
	}

	@Override
	protected ExtendedMassSpectrumTargetsUI createControl(Composite parent) {

		return new ExtendedMassSpectrumTargetsUI(parent, SWT.NONE);
	}

	/**
	 * Events are dropped while the part is hidden. Replay the newest stored
	 * event that this part can display, so targets of a scan selected or
	 * edited in the meantime are shown when the part comes to the front.
	 */
	@Override
	@Focus
	public void setFocus() {

		ExtendedMassSpectrumTargetsUI control = getControl();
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
					break;
				}
			}
		}

		control.setFocus();
	}

	@Override
	protected boolean updateData(List<Object> objects, String topic) {

		if(objects.size() == 1) {
			Object object = objects.get(0);
			if(isPartUpdateEvent(topic)) {
				getControl().updatePart();
			} else if(isScanTopic(topic)) {
				getControl().update(object);
				return true;
			} else if(isIdentificationTopic(topic)) {
				/*
				 * Some senders only post a message, e.g. "Target deleted.".
				 */
				if(object instanceof ITargetSupplier) {
					getControl().update(object);
					return true;
				}
				getControl().updatePart();
			}
		}

		return false;
	}

	@Override
	protected boolean isUpdateTopic(String topic) {

		return isPartUpdateEvent(topic) || //
				isScanTopic(topic) || isIdentificationTopic(topic); //
	}

	private boolean isScanTopic(String topic) {

		return IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION.equals(topic);
	}

	private boolean isIdentificationTopic(String topic) {

		return IChemClipseEvents.TOPIC_IDENTIFICATION_TARGETS_UPDATE_SELECTION.equals(topic);
	}

	private boolean isPartUpdateEvent(String topic) {

		return IChemClipseEvents.TOPIC_PART_UPDATE.equals(topic);
	}
}
