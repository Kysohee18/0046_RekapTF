# ML Kit discovers registrars by name and calls their no-argument constructors.
-keep class com.google.mlkit.**Registrar {
    public <init>();
}
