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
package org.eclipse.chemclipse.support.ui.preferences.fieldeditors;

import org.eclipse.jface.preference.FieldEditor;
import org.eclipse.jface.preference.PreferencePage;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionListener;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Link;
import org.eclipse.ui.dialogs.PreferencesUtil;
import org.eclipse.ui.preferences.IWorkbenchPreferenceContainer;

/**
 * Shows a link to another preference page, e.g. "See &lt;a&gt;Colors and Fonts&lt;/a&gt;".
 * The page opens in the current preference dialog if it is the workbench one,
 * otherwise in a new preference dialog.
 */
public class PreferenceLinkFieldEditor extends FieldEditor {

	public static final String COLORS_AND_FONTS = "org.eclipse.ui.preferencePages.ColorsAndFonts";

	private static final String LINK_X = "LINKX";

	private final String pageId;
	private Link link;

	/**
	 * @param pageId
	 *            the id of the preference page to open
	 * @param text
	 *            the link text, the clickable part enclosed in &lt;a&gt;&lt;/a&gt;
	 * @param parent
	 */
	public PreferenceLinkFieldEditor(String pageId, String text, Composite parent) {

		this.pageId = pageId;
		init(LINK_X, text);
		createControl(parent);
	}

	@Override
	protected void adjustForNumColumns(int numColumns) {

		((GridData)link.getLayoutData()).horizontalSpan = numColumns;
	}

	@Override
	protected void doFillIntoGrid(Composite parent, int numColumns) {

		link = new Link(parent, SWT.NONE);
		link.setText(getLabelText());
		link.setFont(parent.getFont());
		GridData gridData = new GridData(SWT.FILL, SWT.CENTER, false, false);
		gridData.horizontalSpan = numColumns;
		link.setLayoutData(gridData);
		link.addSelectionListener(SelectionListener.widgetSelectedAdapter(_ -> openPage()));
	}

	private void openPage() {

		if(getPage() instanceof PreferencePage preferencePage && preferencePage.getContainer() instanceof IWorkbenchPreferenceContainer container) {
			container.openPage(pageId, null);
		} else {
			PreferencesUtil.createPreferenceDialogOn(link.getShell(), pageId, null, null).open();
		}
	}

	@Override
	protected void doLoad() {

	}

	@Override
	protected void doLoadDefault() {

	}

	@Override
	protected void doStore() {

	}

	@Override
	public int getNumberOfControls() {

		return 1;
	}

	@Override
	public void dispose() {

		if(link != null) {
			link.dispose();
		}
		super.dispose();
	}
}
