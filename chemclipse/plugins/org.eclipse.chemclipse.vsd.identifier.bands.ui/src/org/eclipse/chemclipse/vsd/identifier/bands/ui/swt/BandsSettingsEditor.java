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
package org.eclipse.chemclipse.vsd.identifier.bands.ui.swt;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.chemclipse.processing.supplier.IProcessorPreferences;
import org.eclipse.chemclipse.rcp.ui.icons.core.ApplicationImageFactory;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImage;
import org.eclipse.chemclipse.rcp.ui.icons.core.IApplicationImageProvider;
import org.eclipse.chemclipse.support.ui.menu.ITableMenuEntry;
import org.eclipse.chemclipse.support.ui.swt.ExtendedTableViewer;
import org.eclipse.chemclipse.support.ui.swt.ITableSettings;
import org.eclipse.chemclipse.ux.extension.ui.methods.SettingsUIProvider;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Band;
import org.eclipse.chemclipse.vsd.identifier.bands.model.Bands;
import org.eclipse.chemclipse.vsd.identifier.bands.settings.BandIdentifierSettings;
import org.eclipse.chemclipse.vsd.identifier.bands.ui.internal.provider.BandInputValidator;
import org.eclipse.chemclipse.vsd.identifier.bands.util.BandListUtil;
import org.eclipse.core.runtime.IStatus;
import org.eclipse.core.runtime.Status;
import org.eclipse.jface.dialogs.IDialogConstants;
import org.eclipse.jface.dialogs.InputDialog;
import org.eclipse.jface.dialogs.MessageDialog;
import org.eclipse.swt.SWT;
import org.eclipse.swt.events.SelectionAdapter;
import org.eclipse.swt.events.SelectionEvent;
import org.eclipse.swt.layout.GridData;
import org.eclipse.swt.layout.GridLayout;
import org.eclipse.swt.widgets.Button;
import org.eclipse.swt.widgets.Composite;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Event;
import org.eclipse.swt.widgets.FileDialog;
import org.eclipse.swt.widgets.Listener;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Table;

/**
 * The process settings of the band identifier, shown as a table of:
 * Start | Stop | Label
 */
public class BandsSettingsEditor implements SettingsUIProvider.SettingsUIControl {

	private static final String TITLE = Bands.DESCRIPTION;
	private static final String DELETE = "Delete";

	private static final String TOOLTIP_ADD = "Add a band.";
	private static final String TOOLTIP_EDIT = "Edit the selected band.";
	private static final String TOOLTIP_REMOVE = "Remove the selected bands.";
	private static final String TOOLTIP_REMOVE_ALL = "Remove all bands.";
	private static final String TOOLTIP_DEFAULTS = "Replace the table by the default bands.";
	private static final String TOOLTIP_IMPORT = "Import a band table.";
	private static final String TOOLTIP_EXPORT = "Export the band table.";

	private static final String MESSAGE_ADD = "Add a band: Start | Stop | Label";
	private static final String MESSAGE_EDIT = "Edit the band: Start | Stop | Label";
	private static final String MESSAGE_REMOVE = "Do you want to remove the selected bands?";
	private static final String MESSAGE_REMOVE_ALL = "Do you want to remove all bands?";
	private static final String MESSAGE_DEFAULTS = "Do you want to replace the table by the default bands?";
	private static final String MESSAGE_IMPORT_FAILED = "The band table couldn't be imported.";
	private static final String MESSAGE_EXPORT_SUCCESSFUL = "The band table has been exported.";
	private static final String MESSAGE_EXPORT_FAILED = "The band table couldn't be exported.";

	private final Bands bands = new Bands();
	private final IProcessorPreferences<BandIdentifierSettings> preferences;
	private final List<Listener> listeners = new ArrayList<>();
	private final List<Button> buttons = new ArrayList<>();

	private final Composite control;
	private final BandsListUI listUI;

	public BandsSettingsEditor(Composite parent, IProcessorPreferences<BandIdentifierSettings> preferences, BandIdentifierSettings settings) {

		this.preferences = preferences;
		if(settings != null) {
			bands.load(settings.getBands());
		}

		control = new Composite(parent, SWT.NONE);
		GridLayout gridLayout = new GridLayout(1, false);
		gridLayout.marginWidth = 0;
		gridLayout.marginHeight = 0;
		control.setLayout(gridLayout);

		createToolbar(control);
		listUI = createTable(control);
		listUI.setInput(bands);
	}

	@Override
	public void setEnabled(boolean enabled) {

		for(Button button : buttons) {
			button.setEnabled(enabled);
		}
		listUI.getControl().setEnabled(enabled);
	}

	@Override
	public IStatus validate() {

		return Status.OK_STATUS;
	}

	@Override
	public String getSettings() throws IOException {

		if(preferences != null) {
			BandIdentifierSettings settings = new BandIdentifierSettings();
			settings.setBands(bands.save());
			return preferences.getSerialization().toString(settings);
		}
		return "";
	}

	@Override
	public void addChangeListener(Listener listener) {

		listeners.add(listener);
	}

	@Override
	public Control getControl() {

		return control;
	}

	@Override
	public void restoreDefaults() {

		load(BandIdentifierSettings.DEFAULT_BANDS);
	}

	/**
	 * Replaces the bands of the table.
	 */
	public void load(String items) {

		bands.clear();
		bands.load(items);
		update();
	}

	public String getValues() {

		return bands.save();
	}

	private void createToolbar(Composite parent) {

		Composite composite = new Composite(parent, SWT.NONE);
		GridData gridData = new GridData(GridData.FILL_HORIZONTAL);
		gridData.horizontalAlignment = SWT.END;
		composite.setLayoutData(gridData);
		composite.setLayout(new GridLayout(7, false));

		buttons.add(createButtonAdd(composite));
		buttons.add(createButtonEdit(composite));
		buttons.add(createButtonRemove(composite));
		buttons.add(createButtonRemoveAll(composite));
		buttons.add(createButtonDefaults(composite));
		buttons.add(createButtonImport(composite));
		buttons.add(createButtonExport(composite));
	}

	private BandsListUI createTable(Composite parent) {

		BandsListUI bandsListUI = new BandsListUI(parent, SWT.BORDER | SWT.FULL_SELECTION | SWT.MULTI | SWT.V_SCROLL | SWT.H_SCROLL);
		Table table = bandsListUI.getTable();
		GridData gridData = new GridData(GridData.FILL_BOTH);
		gridData.widthHint = 600;
		gridData.heightHint = 400;
		table.setLayoutData(gridData);

		bandsListUI.setEditEnabled(true);
		bandsListUI.setUpdateListener(this::fireChange);

		ITableSettings tableSettings = bandsListUI.getTableSettings();
		tableSettings.addMenuEntry(new ITableMenuEntry() {

			@Override
			public String getName() {

				return DELETE;
			}

			@Override
			public String getCategory() {

				return TITLE;
			}

			@Override
			public void execute(ExtendedTableViewer extendedTableViewer) {

				removeSelection();
			}
		});
		tableSettings.addKeyEventProcessor((_, e) -> {
			if(e.keyCode == SWT.DEL) {
				removeSelection();
			}
		});
		bandsListUI.applySettings(tableSettings);

		return bandsListUI;
	}

	private Button createButtonAdd(Composite parent) {

		Button button = createButton(parent, TOOLTIP_ADD, IApplicationImage.IMAGE_ADD);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				InputDialog dialog = new InputDialog(getShell(), TITLE, MESSAGE_ADD, BandListUtil.EXAMPLE, new BandInputValidator(bands));
				if(IDialogConstants.OK_ID == dialog.open()) {
					Band band = BandListUtil.parse(dialog.getValue());
					if(band != null) {
						bands.add(band);
						update();
					}
				}
			}
		});

		return button;
	}

	private Button createButtonEdit(Composite parent) {

		Button button = createButton(parent, TOOLTIP_EDIT, IApplicationImage.IMAGE_EDIT);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				if(listUI.getStructuredSelection().getFirstElement() instanceof Band band) {
					List<Band> others = new ArrayList<>(bands);
					others.remove(band);
					InputDialog dialog = new InputDialog(getShell(), TITLE, MESSAGE_EDIT, BandListUtil.format(band), new BandInputValidator(others));
					if(IDialogConstants.OK_ID == dialog.open()) {
						band.copyFrom(BandListUtil.parse(dialog.getValue()));
						update();
					}
				}
			}
		});

		return button;
	}

	private Button createButtonRemove(Composite parent) {

		Button button = createButton(parent, TOOLTIP_REMOVE, IApplicationImage.IMAGE_DELETE);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				removeSelection();
			}
		});

		return button;
	}

	private Button createButtonRemoveAll(Composite parent) {

		Button button = createButton(parent, TOOLTIP_REMOVE_ALL, IApplicationImage.IMAGE_DELETE_ALL);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				if(MessageDialog.openQuestion(getShell(), TITLE, MESSAGE_REMOVE_ALL)) {
					bands.clear();
					update();
				}
			}
		});

		return button;
	}

	private Button createButtonDefaults(Composite parent) {

		Button button = createButton(parent, TOOLTIP_DEFAULTS, IApplicationImage.IMAGE_RESET);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				if(MessageDialog.openQuestion(getShell(), TITLE, MESSAGE_DEFAULTS)) {
					restoreDefaults();
				}
			}
		});

		return button;
	}

	private Button createButtonImport(Composite parent) {

		Button button = createButton(parent, TOOLTIP_IMPORT, IApplicationImage.IMAGE_IMPORT);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				FileDialog fileDialog = new FileDialog(getShell(), SWT.OPEN);
				fileDialog.setText(TOOLTIP_IMPORT);
				fileDialog.setFilterExtensions(Bands.FILTER_EXTENSION, "*.*");
				fileDialog.setFilterNames(Bands.FILTER_NAME, "All Files (*.*)");
				String path = fileDialog.open();
				if(path != null) {
					if(!bands.importItems(new File(path))) {
						MessageDialog.openWarning(getShell(), TITLE, MESSAGE_IMPORT_FAILED);
					}
					update();
				}
			}
		});

		return button;
	}

	private Button createButtonExport(Composite parent) {

		Button button = createButton(parent, TOOLTIP_EXPORT, IApplicationImage.IMAGE_EXPORT);
		button.addSelectionListener(new SelectionAdapter() {

			@Override
			public void widgetSelected(SelectionEvent e) {

				FileDialog fileDialog = new FileDialog(getShell(), SWT.SAVE);
				fileDialog.setOverwrite(true);
				fileDialog.setText(TOOLTIP_EXPORT);
				fileDialog.setFilterExtensions(Bands.FILTER_EXTENSION);
				fileDialog.setFilterNames(Bands.FILTER_NAME);
				fileDialog.setFileName(Bands.FILE_NAME);
				String path = fileDialog.open();
				if(path != null) {
					if(bands.exportItems(new File(path))) {
						MessageDialog.openInformation(getShell(), TITLE, MESSAGE_EXPORT_SUCCESSFUL);
					} else {
						MessageDialog.openWarning(getShell(), TITLE, MESSAGE_EXPORT_FAILED);
					}
				}
			}
		});

		return button;
	}

	private Button createButton(Composite parent, String tooltip, String image) {

		Button button = new Button(parent, SWT.PUSH);
		button.setToolTipText(tooltip);
		button.setImage(ApplicationImageFactory.getInstance().getImage(image, IApplicationImageProvider.SIZE_16x16));

		return button;
	}

	private void removeSelection() {

		List<?> selection = listUI.getStructuredSelection().toList();
		if(!selection.isEmpty() && MessageDialog.openQuestion(getShell(), TITLE, MESSAGE_REMOVE)) {
			bands.removeAll(selection);
			update();
		}
	}

	private void update() {

		listUI.setInput(bands);
		fireChange();
	}

	private void fireChange() {

		Event event = new Event();
		event.widget = control;
		event.display = control.getDisplay();
		for(Listener listener : listeners) {
			listener.handleEvent(event);
		}
	}

	private Shell getShell() {

		return control.getShell();
	}
}
