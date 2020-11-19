package com.aimexpert.engine.helper.compat;

/**
 *
 */

public class ObjectsCompat {

	/**
	 * Null-safe equivalent of {@code a.equals(b)}.
	 */
	public static boolean equals(Object a, Object b) {
		return (a == null) ? (b == null) : a.equals(b);
	}
}
