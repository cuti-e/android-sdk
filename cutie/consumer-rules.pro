# CutiE SDK ProGuard Rules

# Keep all public API classes
-keep class com.cutie.sdk.CutiE { *; }
-keep class com.cutie.sdk.CutiEFeedbackView { *; }
-keep class com.cutie.sdk.Conversation { *; }
-keep class com.cutie.sdk.Message { *; }
-keep class com.cutie.sdk.Tag { *; }
-keep class com.cutie.sdk.ConversationCategory { *; }
-keep class com.cutie.sdk.ConversationStatus { *; }
-keep class com.cutie.sdk.ConversationPriority { *; }
-keep class com.cutie.sdk.SenderType { *; }
-keep class com.cutie.sdk.CutiEException { *; }
-keep class com.cutie.sdk.CutiEException$* { *; }

# Keep Moshi generated adapters
-keep class com.cutie.sdk.**JsonAdapter { *; }
-keepclassmembers class com.cutie.sdk.** {
    @com.squareup.moshi.* <methods>;
}
