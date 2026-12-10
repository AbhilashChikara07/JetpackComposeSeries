# Preserve readable line numbers and source file names in Play Console crash reports
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Preserve annotations and generic signatures (required for Gson, Retrofit, Room)
-keepattributes *Annotation*,Signature,InnerClasses,EnclosingMethod

# Gson & JSON DTO models
-keep class com.google.gson.** { *; }
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keep class com.chikara.jetpackcomposeseries.feature.movies.data.remote.dto.** { *; }
-keep class com.chikara.jetpackcomposeseries.feature.profile.data.remote.dto.** { *; }
-keep class com.chikara.jetpackcomposeseries.feature.chat.data.local.remote.** { *; }

# Retrofit service interfaces
-keep interface com.chikara.jetpackcomposeseries.feature.movies.data.remote.ApiService { *; }
-keep,allowobfuscation,allowshrinking interface retrofit2.Call
-keep,allowobfuscation,allowshrinking class retrofit2.Response

# Room database & entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class * { *; }

# Keep @Keep annotated classes and members
-keep @androidx.annotation.Keep class * { *; }
-keepclassmembers class * {
    @androidx.annotation.Keep *;
}
