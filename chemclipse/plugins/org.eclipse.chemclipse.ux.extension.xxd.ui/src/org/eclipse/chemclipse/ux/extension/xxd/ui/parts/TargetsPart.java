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
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.parts;

import java.util.List;

import org.eclipse.chemclipse.model.identifier.IIdentificationTarget;
import org.eclipse.chemclipse.model.selection.IChromatogramSelection;
import org.eclipse.chemclipse.support.events.IChemClipseEvents;
import org.eclipse.chemclipse.ux.extension.ui.parts.AbstractPart;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.swt.ExtendedTargetsUI;
import org.eclipse.e4.ui.di.Focus;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import jakarta.inject.Inject;

public class TargetsPart extends AbstractPart<ExtendedTargetsUI> {

	private static final String TOPIC = IChemClipseEvents.TOPIC_PEAK_XXD_UPDATE_SELECTION;

	@Inject
	public TargetsPart(Composite parent) {

		super(parent, TOPIC, Activator.getDefault().getDataUpdateSupport());
	}

	@Override
	protected ExtendedTargetsUI createControl(Composite parent) {

		return new ExtendedTargetsUI(parent, SWT.NONE);
	}

	@Override
	@Focus
	public void setFocus() {

		ExtendedTargetsUI control = getControl();
		if(control != null) {
			control.setFocus();
		}
	}

	@Override
	protected boolean updateData(List<Object> objects, String topic) {

		if(objects.size() == 1) {
			if(isCloseEvent(topic)) {
				getControl().clear();
				getControl().updateChromatogram(null);
				unloadData();
				return true;
			} else {
				Object object = objects.get(0);
				if(isChromatogramTopic(topic)) {
					if(object instanceof IChromatogramSelection chromatogramSelection) {
						getControl().updateChromatogram(chromatogramSelection);
						return true;
					}
				} else if(isPartUpdateEvent(topic)) {
					getControl().updatePart();
				} else if(isTargetTopic(topic)) {
					if(object instanceof IIdentificationTarget identificationTarget) {
						getControl().updateTarget(identificationTarget);
						return true;
					}
				} else if(isScanTopic(topic) || isPeakTopic(topic) || isIdentificationTopic(topic)) {
					getControl().updateOther(object);
					return true;
				}
			}
		}

		return false;
	}

	@Override
	protected boolean isUpdateTopic(String topic) {

		return isChromatogramTopic(topic) || //
				isScanTopic(topic) || //
				isPeakTopic(topic) || //
				isIdentificationTopic(topic) || //
				isTargetTopic(topic) || //
				isPartUpdateEvent(topic) || //
				isCloseEvent(topic); //
	}

	private boolean isChromatogramTopic(String topic) {

		return IChemClipseEvents.TOPIC_CHROMATOGRAM_XXD_UPDATE_SELECTION.equals(topic);
	}

	private boolean isScanTopic(String topic) {

		return IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION.equals(topic);
	}

	private boolean isPeakTopic(String topic) {

		return TOPIC.equals(topic);
	}

	private boolean isIdentificationTopic(String topic) {

		return IChemClipseEvents.TOPIC_IDENTIFICATION_TARGETS_UPDATE_SELECTION.equals(topic);
	}

	private boolean isTargetTopic(String topic) {

		return IChemClipseEvents.TOPIC_IDENTIFICATION_TARGET_UPDATE.equals(topic);
	}

	private boolean isPartUpdateEvent(String topic) {

		return IChemClipseEvents.TOPIC_PART_UPDATE.equals(topic);
	}

	private boolean isCloseEvent(String topic) {

		return IChemClipseEvents.TOPIC_EDITOR_CHROMATOGRAM_CLOSE.equals(topic);
	}
}
