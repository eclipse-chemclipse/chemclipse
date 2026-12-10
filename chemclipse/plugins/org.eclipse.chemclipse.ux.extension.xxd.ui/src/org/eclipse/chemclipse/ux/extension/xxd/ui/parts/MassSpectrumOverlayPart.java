/*******************************************************************************
 * Copyright (c) 2018, 2026 Lablicate GmbH.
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
package org.eclipse.chemclipse.ux.extension.xxd.ui.parts;

import java.util.List;

import org.eclipse.chemclipse.support.events.IChemClipseEvents;
import org.eclipse.chemclipse.ux.extension.ui.parts.AbstractPart;
import org.eclipse.chemclipse.ux.extension.xxd.ui.Activator;
import org.eclipse.chemclipse.ux.extension.xxd.ui.swt.ExtendedMassSpectrumOverlayUI;
import org.eclipse.e4.ui.di.Focus;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import jakarta.inject.Inject;

public class MassSpectrumOverlayPart extends AbstractPart<ExtendedMassSpectrumOverlayUI> {

	private static final String TOPIC = IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION;

	private boolean updatePending = false;

	@Inject
	public MassSpectrumOverlayPart(Composite parent) {

		super(parent, TOPIC, Activator.getDefault().getDataUpdateSupport());
	}

	@Override
	@Focus
	public void setFocus() {

		getControl().update();
	}

	@Override
	protected ExtendedMassSpectrumOverlayUI createControl(Composite parent) {

		return new ExtendedMassSpectrumOverlayUI(parent, SWT.NONE);
	}

	@Override
	protected boolean updateData(List<Object> objects, String topic) {

		/*
		 * Editors announce their scan synchronously from @PostConstruct,
		 * before the part object is set, and from @PreDestroy, before the
		 * part is removed. Defer, so that the editor list is up to date.
		 * Several events in a row cause only one update.
		 */
		if(!updatePending) {
			updatePending = true;
			getControl().getDisplay().asyncExec(() -> {
				updatePending = false;
				ExtendedMassSpectrumOverlayUI control = getControl();
				if(control != null && !control.isDisposed()) {
					control.update();
				}
			});
		}
		return true;
	}

	@Override
	protected boolean isUpdateTopic(String topic) {

		return IChemClipseEvents.TOPIC_SCAN_XXD_UPDATE_SELECTION.equals(topic) || IChemClipseEvents.TOPIC_MASS_SPECTRUM_UPDATE_SELECTION.equals(topic);
	}

	@Override
	protected void preDestroy() {

		getControl().dispose();
		super.preDestroy();
	}
}
