package pl.endernoch.optionsicon;

import org.lwjgl.system.JNI;
import org.lwjgl.system.macosx.ObjCRuntime;

/** macOS only: makes the waiting keeper process leave the Dock and the screen. */
final class MacApp {
	/** NSApplicationActivationPolicyProhibited: no Dock icon, no menu bar, no windows. */
	private static final long POLICY_PROHIBITED = 2;

	private MacApp() {
	}

	/**
	 * The keeper waits on the main thread, which on macOS also runs the app's event loop, so without this
	 * the closed game would stay in the Dock as a frozen app ("not responding") until the new game ends.
	 * Must run on the main thread.
	 */
	static void leaveDock() {
		if (!System.getProperty("os.name", "").startsWith("Mac")) {
			return;
		}
		try {
			long msgSend = ObjCRuntime.getLibrary().getFunctionAddress("objc_msgSend");
			long app = JNI.invokePPP(ObjCRuntime.objc_getClass("NSApplication"),
				ObjCRuntime.sel_getUid("sharedApplication"), msgSend);
			if (app == 0) {
				return;
			}
			JNI.invokePPPV(app, ObjCRuntime.sel_getUid("hide:"), 0L, msgSend);
			JNI.invokePPPP(app, ObjCRuntime.sel_getUid("setActivationPolicy:"), POLICY_PROHIBITED, msgSend);
		} catch (Throwable t) {
			OptionsIcon.LOGGER.warn("Could not remove the waiting game from the Dock", t);
		}
	}
}
