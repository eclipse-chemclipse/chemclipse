/*******************************************************************************
 * Copyright (c) 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 * 
 * Contributors:
 * Lorenz Gerber- initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.xxd.process.supplier.pca.ui.parts;

import java.util.List;

import org.eclipse.chemclipse.xxd.process.supplier.pca.model.EvaluationPCA;
import org.eclipse.chemclipse.xxd.process.supplier.pca.ui.swt.ExtendedLoadingBarChart;
import org.eclipse.e4.ui.di.Focus;
import org.eclipse.swt.SWT;
import org.eclipse.swt.widgets.Composite;

import jakarta.inject.Inject;

public class LoadingBarChartPart extends AbstractPartPCA<ExtendedLoadingBarChart> {

	@Inject
	public LoadingBarChartPart(Composite parent) {

		super(parent);
	}

	@Override
	@Focus
	public void setFocus() {

		ExtendedLoadingBarChart control = getControl();
		if(control != null) {
			control.setFocus();
		}
	}

	@Override
	protected ExtendedLoadingBarChart createControl(Composite parent) {

		return new ExtendedLoadingBarChart(parent, SWT.NONE);
	}

	@Override
	protected boolean updateData(List<Object> objects, String topic) {

		if(objects.size() == 1) {
			if(isUnloadEvent(topic)) {
				getControl().setInput(null);
				unloadData();
				return false;
			} else if(isUpdateColorSchemeEvent(topic) || isUpdateLabelsEvent(topic) || isUpdateGroupsEvent(topic)) {
				getControl().updatePlot();
				return false;
			} else {
				Object object = objects.get(0);
				if(object instanceof EvaluationPCA) {
					getControl().setInput((EvaluationPCA)object);
					return true;
				} else {
					getControl().setInput(null);
					unloadData();
					return false;
				}
			}
		}
		return false;
	}

}
