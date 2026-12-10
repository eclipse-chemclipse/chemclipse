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
package org.eclipse.chemclipse.ux.extension.msd.ui.internal.support;

import org.eclipse.jface.resource.ColorRegistry;
import org.eclipse.swtchart.extensions.core.IAxisSettings;
import org.eclipse.ui.PlatformUI;

public class ChartThemeSupport {

	private ChartThemeSupport() {

	}

	/**
	 * Applies the theme colors {@code <part>.LineColor} and {@code <part>.GridColor}
	 * contributed via org.eclipse.ui.themes, so that dark.css can invert them.
	 */
	public static void themeAxis(IAxisSettings axisSettings, String part) {

		ColorRegistry colorRegistry = PlatformUI.getWorkbench().getThemeManager().getCurrentTheme().getColorRegistry();
		axisSettings.setColor(colorRegistry.get(part + ".LineColor"));
		axisSettings.setGridColor(colorRegistry.get(part + ".GridColor"));
	}
}
