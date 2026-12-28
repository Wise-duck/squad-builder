-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Kakao SDK parses these with Gson and ships no rules for them.
-keep class com.kakao.sdk.**.model.* { <fields>; }

# Credential Manager loads the Play services provider by reflection.
-if class androidx.credentials.CredentialManager
-keep class androidx.credentials.playservices.** { *; }

# Sent to analytics as screen_class.
-keepnames class * implements com.wiseduck.squadbuilder.feature.screens.SquadBuilderScreen
