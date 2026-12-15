# Reglas para la versión optimizada.
# Nuestro código se conserva completo (por seguridad); las librerías sí se optimizan.
-keep class com.tua.** { *; }
-keepattributes *Annotation*, Signature, InnerClasses, EnclosingMethod

# Si alguna librería menciona clases opcionales que no existen, no detener la compilación
-ignorewarnings
-dontwarn **
