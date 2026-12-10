/*******************************************************************************
 * Copyright (c) 2008, 2026 Lablicate GmbH.
 *
 * This program and the accompanying materials are made
 * available under the terms of the Eclipse Public License 2.0
 * which is available at https://www.eclipse.org/legal/epl-2.0/
 *
 * SPDX-License-Identifier: EPL-2.0
 *
 * Contributors:
 * Philip Wenig - initial API and implementation
 * Matthias Mailänder - reimplemented using Eclipse API
 *******************************************************************************/
package org.eclipse.chemclipse.ux.extension.xxd.ui.internal.handlers;

import org.eclipse.chemclipse.logging.core.Logger;
import org.eclipse.chemclipse.progress.core.InfoType;
import org.eclipse.chemclipse.progress.core.StatusLineLogger;
import org.eclipse.chemclipse.rcp.app.undo.UndoContextFactory;
import org.eclipse.chemclipse.ux.extension.xxd.ui.l10n.ExtensionMessages;
import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.commands.operations.IOperationHistory;
import org.eclipse.core.commands.operations.IUndoContext;
import org.eclipse.core.commands.operations.OperationHistoryFactory;
import org.eclipse.e4.core.di.annotations.CanExecute;
import org.eclipse.e4.core.di.annotations.Execute;
import org.eclipse.e4.ui.services.IServiceConstants;
import org.eclipse.swt.SWT;
import org.eclipse.swt.custom.CCombo;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.graphics.Cursor;
import org.eclipse.swt.widgets.Combo;
import org.eclipse.swt.widgets.Control;
import org.eclipse.swt.widgets.Display;
import org.eclipse.swt.widgets.Shell;
import org.eclipse.swt.widgets.Spinner;
import org.eclipse.swt.widgets.Text;
import org.eclipse.ui.handlers.HandlerUtil;

import jakarta.inject.Named;

/**
 * Undos the last data operation. The e4 annotations serve the toolbar item
 * from fragment.e4xmi, the {@link AbstractHandler} methods serve the platform
 * command org.eclipse.ui.edit.undo from plugin.xml, which carries the key
 * binding of each operating system.
 */
public class UndoOperationHandler extends AbstractHandler {

	private static final Logger logger = Logger.getLogger(UndoOperationHandler.class);

	@CanExecute
	boolean canExecute() {

		return OperationHistoryFactory.getOperationHistory().canUndo(UndoContextFactory.getUndoContext());
	}

	@Execute
	public void execute(final @Named(IServiceConstants.ACTIVE_SHELL) Shell shell) {

		undo(shell);
	}

	@Override
	public boolean isEnabled() {

		return canExecute();
	}

	/**
	 * A focused text field keeps its own undo, so the key stroke is left to the
	 * widget.
	 */
	@Override
	public boolean isHandled() {

		Display display = Display.getCurrent();
		if(display == null) {
			return true;
		}
		Control control = display.getFocusControl();
		return !(control instanceof Text || control instanceof StyledText || control instanceof Combo || control instanceof CCombo || control instanceof Spinner);
	}

	@Override
	public Object execute(ExecutionEvent event) {

		undo(HandlerUtil.getActiveShell(event));
		return null;
	}

	private void undo(Shell shell) {

		Cursor cursor = shell != null ? shell.getCursor() : null;
		try {
			if(shell != null) {
				shell.setCursor(shell.getDisplay().getSystemCursor(SWT.CURSOR_WAIT));
			}
			IOperationHistory operationHistory = OperationHistoryFactory.getOperationHistory();
			IUndoContext undoContext = UndoContextFactory.getUndoContext();
			operationHistory.undo(undoContext, null, null);
			StatusLineLogger.setInfo(InfoType.MESSAGE, ExtensionMessages.undoOperationFinished);
		} catch(ExecutionException e) {
			logger.warn(e);
			StatusLineLogger.setInfo(InfoType.ERROR_MESSAGE, ExtensionMessages.undoOperationFailed);
		} finally {
			if(shell != null && !shell.isDisposed()) {
				shell.setCursor(cursor);
			}
		}
	}
}
