// קובץ הבנייה הראשי של הפרויקט
plugins {
    alias(libs.plugins.android.application) apply false
    // מחבר את האפליקציה ל-Firebase לפי הקובץ app/google-services.json
    id("com.google.gms.google-services") version "4.5.0" apply false
}
