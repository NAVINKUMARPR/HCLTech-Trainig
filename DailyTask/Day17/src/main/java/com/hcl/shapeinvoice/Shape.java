package com.hcl.shapeinvoice;

/**
 * Sealed hierarchy permitting only Circle, Rectangle, and Triangle.
 */
public sealed interface Shape permits Circle, Rectangle, Triangle {
}
