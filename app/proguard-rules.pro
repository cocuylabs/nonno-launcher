# Navigation 3 keys are serialized by kotlinx.serialization; the plugin keeps what it needs.
# Add project-specific keep rules here only when R8 breaks something.

# Referenced by name from res/drawable/splash_window.xml.
-keep class xyz.cocuylabs.nonno.ui.SplashWordmarkDrawable { <init>(); }
