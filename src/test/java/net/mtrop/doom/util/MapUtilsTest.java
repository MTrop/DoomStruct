/*******************************************************************************
 * Copyright (c) 2015-2023 Matt Tropiano
 * This program and the accompanying materials are made available under the 
 * terms of the GNU Lesser Public License v2.1 which accompanies this 
 * distribution, and is available at
 * http://www.gnu.org/licenses/old-licenses/lgpl-2.1.html
 ******************************************************************************/
package net.mtrop.doom.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;

import org.junit.jupiter.api.Test;

import net.mtrop.doom.bsp.BSPFormat;
import net.mtrop.doom.exception.MapException;
import net.mtrop.doom.map.MapFormat;


public final class MapUtilsTest
{
	private static final File TEST_DOOM = new File("src/test/resources/doommap.wad");
	private static final File TEST_DOOM_XNOD = new File("src/test/resources/doommap-xnod.wad");
	private static final File TEST_DOOM_ZNOD = new File("src/test/resources/doommap-znod.wad");
	private static final File TEST_DOOM_ZGLN = new File("src/test/resources/doommap-zgln.wad");
	private static final File TEST_HEXEN = new File("src/test/resources/hexenmap.wad");
	private static final File TEST_UDMF = new File("src/test/resources/udmfmap.wad"); // XGL3 nodes

	@Test
	public void doMapFormatDoomTest() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		), MapFormat.DOOM);
	}

	@Test
	public void doMapFormatDoomTest2() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapFormat(wad, "MAP07")
		), MapFormat.DOOM);
	}

	@Test
	public void doMapFormatHexenTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		), MapFormat.HEXEN);
	}
	
	@Test
	public void doMapFormatHexenTest2() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapFormat(wad, "MAP01")
		), MapFormat.HEXEN);
	}
	
	@Test
	public void doMapFormatUDMFTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		), MapFormat.UDMF);
	}
	
	@Test
	public void doMapFormatUDMFTest2() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapFormat(wad, "DM01")
		), MapFormat.UDMF);
	}
	
	@Test
	public void doMapEntryCountDoomTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		), Integer.valueOf(11));
	}
	
	@Test
	public void doMapEntryCountHexenTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		), Integer.valueOf(13));
	}
	
	@Test
	public void doMapEntryCountUDMFTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		), Integer.valueOf(7));
	}

	@Test
	public void doMapEntryDoomTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		), "MAP07");
	}
	
	@Test
	public void doMapEntryHexenTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		), "MAP01");
	}
	
	@Test
	public void doMapEntryUDMFTest() throws Exception
	{
		 assertEquals(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		), "DM01");
	}

	@Test
	public void doDoomBSPTypeTest() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) ->
			 MapUtils.getBSPFormat(wad, 0)
		), BSPFormat.DOOM);
	}

	@Test
	public void doDoomBSPTypeTest2() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM, (wad) ->
			 MapUtils.getBSPFormat(wad, "MAP07")
		), BSPFormat.DOOM);
	}

	@Test
	public void doDoomBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> {
			try {
				return MapUtils.createBSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomBSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> {
			try {
				return MapUtils.createBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomXNODBSPTypeTest() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) ->
			 MapUtils.getBSPFormat(wad, 0)
		), BSPFormat.XNOD);
	}

	@Test
	public void doDoomXNODBSPTypeTest2() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) ->
			 MapUtils.getBSPFormat(wad, "MAP07")
		), BSPFormat.XNOD);
	}

	@Test
	public void doDoomXNODBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) -> {
			try {
				return MapUtils.createXNODBSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomXNODBSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) -> {
			try {
				return MapUtils.createXNODBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZNODBSPTypeTest() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) ->
			 MapUtils.getBSPFormat(wad, 0)
		), BSPFormat.ZNOD);
	}

	@Test
	public void doDoomZNODBSPTypeTest2() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) ->
			 MapUtils.getBSPFormat(wad, "MAP07")
		), BSPFormat.ZNOD);
	}

	@Test
	public void doDoomZNODBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) -> {
			try {
				return MapUtils.createXNODBSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZNODBSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) -> {
			try {
				return MapUtils.createXNODBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZGLNBSPTypeTest() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) ->
			 MapUtils.getBSPFormat(wad, 0)
		), BSPFormat.ZGLN);
	}

	@Test
	public void doDoomZGLNBSPTypeTest2() throws Exception
	{
		assertEquals(WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) ->
			 MapUtils.getBSPFormat(wad, "MAP07")
		), BSPFormat.ZGLN);
	}

	@Test
	public void doDoomZGLNBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) -> {
			try {
				return MapUtils.createXGLNBSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZGLNBSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) -> {
			try {
				return MapUtils.createXGLNBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

}
