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
package org.eclipse.chemclipse.ux.extension.xxd.ui.internal.handlers;

import org.eclipse.chemclipse.support.ui.workbench.Perspectives;
import org.eclipse.e4.core.contexts.IEclipseContext;
import org.eclipse.e4.core.di.annotations.Evaluate;

/**
 * Visible when: the active perspective has no open menu of its own.
 */
public class OpenChromatogramVisibility {

	@Evaluate
	public boolean evaluate(IEclipseContext context) {

		return !Perspectives.isActive(context, Perspectives.MALDI, Perspectives.NMR, Perspectives.PCR, Perspectives.GENE_ANALYSIS);
	}
}
