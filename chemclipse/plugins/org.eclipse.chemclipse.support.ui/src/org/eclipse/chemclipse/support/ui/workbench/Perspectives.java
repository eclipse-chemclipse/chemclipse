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
 * Matthias Mailänder - initial API and implementation
 *******************************************************************************/
package org.eclipse.chemclipse.support.ui.workbench;

import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.ui.model.application.ui.advanced.MPerspective;
import org.eclipse.e4.ui.model.application.ui.basic.MWindow;
import org.eclipse.e4.ui.workbench.modeling.EModelService;

/**
 * Restricts handlers to perspectives, e.g. from a method annotated with @CanExecute.
 */
public final class Perspectives {

	public static final String DATA_ANALYSIS = "org.eclipse.chemclipse.ux.extension.xxd.ui.perspective.main"; //$NON-NLS-1$
	public static final String HPLC_DAD = "org.eclipse.chemclipse.ux.extension.xxd.ui.perspective.wsd"; //$NON-NLS-1$
	public static final String MALDI = "org.eclipse.chemclipse.ux.extension.xxd.ui.perspective.maldi"; //$NON-NLS-1$
	public static final String NMR = "org.eclipse.chemclipse.nmr.processing.supplier.base.ui.perspective.nmr"; //$NON-NLS-1$
	public static final String PCR = "org.eclipse.chemclipse.ux.extension.pcr.ui.perspective.pcr"; //$NON-NLS-1$
	public static final String GENE_ANALYSIS = "org.eclipse.chemclipse.ux.extension.xxd.ui.perspective.dsd"; //$NON-NLS-1$

	private Perspectives() {

	}

	/**
	 * Returns whether the active perspective of the context's window is one of the given perspectives.
	 */
	public static boolean isActive(IEclipseContext context, String... perspectiveIds) {

		if(context == null) {
			return false;
		}

		MWindow window = context.get(MWindow.class);
		EModelService modelService = context.get(EModelService.class);
		if(window == null || modelService == null) {
			return false;
		}

		MPerspective perspective = modelService.getActivePerspective(window);
		if(perspective == null) {
			return false;
		}

		String elementId = perspective.getElementId();
		for(String perspectiveId : perspectiveIds) {
			if(perspectiveId.equals(elementId)) {
				return true;
			}
		}

		return false;
	}
}
