/*******************************************************************************
 * Copyright (c) 2023-2026 Black Rook Software
 * This program and the accompanying materials are made available under 
 * the terms of the MIT License, which accompanies this distribution.
 ******************************************************************************/
package net.mtrop.doom.struct.utils;

/**
 * Fixed-point arithmetic functions.
 * These are inline functions that do not create new objects for each execution.
 * @author Matthew Tropiano
 */
public class FixedPoint 
{
	private FixedPoint() {} // Don't instantiate.
	
	/**
	 * Converts a floating-point number to a 16.16 fixed point number.
	 * Due to the nature of the conversion, this will result in a loss of precision -
	 * the maximum that the float-point value can be is 65535, roughly the size of a short.
	 * @param value the input value.
	 * @return the fixed-point value of the floating-point value.
	 */
	public static int floatToFixed1616(float value)
	{
		return floatToFixed(16, value);
	}
	
	/**
	 * Converts a fixed-point 16.16 number to a floating-point number.
	 * @param fixed1616 the fixed-point value.
	 * @return the floating-point number.
	 */
	public static float fixed1616ToFloat(int fixed1616)
	{
		return fixedToFloat(16, fixed1616);
	}
	
	/**
	 * Adds a 16.16 fixed-point number to another 16.16 fixed point number.
	 * @param fixed1616a the first number.
	 * @param fixed1616b the second number.
	 * @return the result in 16.16 fixed-point.
	 */
	public static int add1616(int fixed1616a, int fixed1616b)
	{
		return fixed1616a + fixed1616b;
	}
	
	/**
	 * Subtracts a 16.16 fixed-point number from another 16.16 fixed point number.
	 * @param fixed1616a the first number.
	 * @param fixed1616b the second number.
	 * @return the result in 16.16 fixed-point.
	 */
	public static int sub1616(int fixed1616a, int fixed1616b)
	{
		return fixed1616a - fixed1616b;
	}
	
	/**
	 * Multiplies a 16.16 fixed-point number by another 16.16 fixed point number.
	 * @param fixed1616a the first number.
	 * @param fixed1616b the second number.
	 * @return the result in 16.16 fixed-point.
	 */
	public static int mul1616(int fixed1616a, int fixed1616b)
	{
		long mul = (long)fixed1616a * (long)fixed1616b;
		return (int)((mul >> 16) & 0x0ffffffffL);
	}

	/**
	 * Converts a fixed-point integer value to a double.
	 * @param fractionBits the fraction/mantissa bits of the value.
	 * @param value the value to convert.
	 * @return the double value.
	 */
	public static double fixedToDouble(final int fractionBits, int value)
	{
		final int baseBits = 32 - fractionBits;
		final int BASE_MASK = 0xffffffff >>> fractionBits;
		final int FRACTION_MASK = 0xffffffff >>> baseBits;
	
		int b = (value & (BASE_MASK << fractionBits)) >> fractionBits;
		int m = (value & FRACTION_MASK);
		
		return (double)b + ((double)m / (1 << fractionBits)); 
	}

	/**
	 * Converts a fixed-point integer value to a float.
	 * @param fractionBits the fraction/mantissa bits of the value.
	 * @param value the value to convert.
	 * @return the float value.
	 */
	public static float fixedToFloat(final int fractionBits, int value)
	{
		final int baseBits = 32 - fractionBits;
		final int BASE_MASK = 0xffffffff >>> fractionBits;
		final int FRACTION_MASK = 0xffffffff >>> baseBits;
	
		int b = (value & (BASE_MASK << fractionBits)) >> fractionBits;
		int m = (value & FRACTION_MASK);
		
		return (float)b + ((float)m / (1 << fractionBits)); 
	}

	/**
	 * Converts a fixed-point integer value to a double.
	 * @param fractionBits the fraction/mantissa bits of the value.
	 * @param value the value to convert.
	 * @return the integer value.
	 */
	public static int doubleToFixed(final int fractionBits, double value)
	{
		final int baseBits = 32 - fractionBits;
		final int BASE_MASK = 0xffffffff >>> fractionBits;
		final int FRACTION_MASK = 0xffffffff >>> baseBits;
	
		int b = BASE_MASK & ((int)value);
		int m = (int)((value % 1.0) * (1 << fractionBits)) & FRACTION_MASK;
		
		return (b << fractionBits) | m;
	}

	/**
	 * Converts a fixed-point integer value to a double.
	 * @param fractionBits the fraction/mantissa bits of the value.
	 * @param value the value to convert.
	 * @return the integer value.
	 */
	public static int floatToFixed(final int fractionBits, float value)
	{
		final int baseBits = 32 - fractionBits;
		final int BASE_MASK = 0xffffffff >>> fractionBits;
		final int FRACTION_MASK = 0xffffffff >>> baseBits;
	
		int b = BASE_MASK & ((int)value);
		int m = (int)((value % 1.0) * (1 << fractionBits)) & FRACTION_MASK;
		
		return (b << fractionBits) | m;
	}
	
}
