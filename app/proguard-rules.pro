# yt-dlp / ffmpeg are loaded through JNI and execute native binaries at
# runtime, so their Java wrappers must survive shrinking.
-keep class com.yausername.** { *; }
-keep class com.arthenica.ffmpegkit.** { *; }
-keep class com.arthenica.mobileffmpeg.** { *; }

# ZipUtils (used to unpack the Python runtime on first launch) uses
# Apache Commons Compress, which loads several classes reflectively.
-keep class org.apache.commons.compress.** { *; }
-keep class org.apache.commons.io.** { *; }
-dontwarn org.apache.commons.compress.**
-dontwarn org.apache.commons.io.**

# NewPipeExtractor resolves services and parsers reflectively.
-keep class org.schabi.newpipe.extractor.** { *; }
-dontwarn org.schabi.newpipe.extractor.**

# Rhino (JavaScript engine used by NewPipe) references desktop-only java.beans.
-dontwarn java.beans.**
