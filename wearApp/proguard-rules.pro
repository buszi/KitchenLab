# The libraries bring their own rules. Add one here only for code that breaks in a release build without it.

# Readable stack traces. The release workflow keeps the mapping file.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile
