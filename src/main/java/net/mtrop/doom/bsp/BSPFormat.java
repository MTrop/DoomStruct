package net.mtrop.doom.bsp;

import java.nio.charset.StandardCharsets;

/**
 * Enumeration of BSP format types.
 * @author Matthew Tropiano
 * @since 2.23.0
 */
public enum BSPFormat 
{
	/** Regular Doom format. */
	DOOM
	{
		@Override
		public byte[] getMagicNumberBytes() 
		{
			return new byte[0];
		}
	},
	
	/** DeepBSPv4 format. */
	DEEP
	{
		@Override
		public byte[] getMagicNumberBytes()
		{
			return "xNd4\0\0\0\0".getBytes(StandardCharsets.US_ASCII);
		}
	},
	
	/** XNOD format. */
	XNOD,
	/** XGLN format. */
	XGLN,
	/** XGL2 format. */
	XGL2,
	/** XGL3 format. */
	XGL3,
	/** ZNOD format. */
	ZNOD,
	/** ZGLN format. */
	ZGLN,
	/** ZGL2 format. */
	ZGL2,
	/** ZGL3 format. */
	ZGL3,
	;
	
	/**
	 * @return this type as a magic number byte sequence.
	 */
	public byte[] getMagicNumberBytes()
	{
		return name().getBytes(StandardCharsets.US_ASCII);
	}
	
	/**
	 * @return this type as a magic number integer.
	 */
	public int getMagicNumber()
	{
		byte[] b = getMagicNumberBytes();
		return (b[0] << 24) | (b[1] << 16) | (b[2] << 8) | b[3];
	}
}
