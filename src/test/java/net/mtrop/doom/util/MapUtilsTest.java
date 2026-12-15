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
	private static final File TEST_DOOM_DEEP = new File("src/test/resources/doommap-deep.wad");
	private static final File TEST_DOOM_XNOD = new File("src/test/resources/doommap-xnod.wad");
	private static final File TEST_DOOM_ZNOD = new File("src/test/resources/doommap-znod.wad");
	private static final File TEST_DOOM_ZGLN = new File("src/test/resources/doommap-zgln.wad");
	private static final File TEST_HEXEN = new File("src/test/resources/hexenmap.wad");
	private static final File TEST_UDMF = new File("src/test/resources/udmfmap.wad"); // XGL3 nodes

	@Test
	public void doMapFormatDoomTest() throws Exception
	{
		assertEquals(MapFormat.DOOM, WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		));
	}

	@Test
	public void doMapFormatDoomTest2() throws Exception
	{
		assertEquals(MapFormat.DOOM, WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapFormat(wad, "MAP07")
		));
	}

	@Test
	public void doMapFormatHexenTest() throws Exception
	{
		 assertEquals(MapFormat.HEXEN, WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		));
	}
	
	@Test
	public void doMapFormatHexenTest2() throws Exception
	{
		 assertEquals(MapFormat.HEXEN, WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapFormat(wad, "MAP01")
		));
	}
	
	@Test
	public void doMapFormatUDMFTest() throws Exception
	{
		 assertEquals(MapFormat.UDMF, WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapFormat(wad, 0)
		));
	}
	
	@Test
	public void doMapFormatUDMFTest2() throws Exception
	{
		 assertEquals(MapFormat.UDMF, WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapFormat(wad, "DM01")
		));
	}
	
	@Test
	public void doMapEntryCountDoomTest() throws Exception
	{
		 assertEquals(Integer.valueOf(11), WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		));
	}
	
	@Test
	public void doMapEntryCountHexenTest() throws Exception
	{
		 assertEquals(Integer.valueOf(13), WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		));
	}
	
	@Test
	public void doMapEntryCountUDMFTest() throws Exception
	{
		 assertEquals(Integer.valueOf(7), WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getMapEntryCount(wad, 0)
		));
	}

	@Test
	public void doMapEntryDoomTest() throws Exception
	{
		 assertEquals("MAP07", WadUtils.openWadAndGet(TEST_DOOM, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		));
	}
	
	@Test
	public void doMapEntryHexenTest() throws Exception
	{
		 assertEquals("MAP01", WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		));
	}
	
	@Test
	public void doMapEntryUDMFTest() throws Exception
	{
		 assertEquals("DM01", WadUtils.openWadAndGet(TEST_UDMF, (wad) -> 
			MapUtils.getAllMapHeaders(wad)[0]
		));
	}

	@Test
	public void doDoomMapTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> {
			try {
				return MapUtils.createDoomMap(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomMapTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> {
			try {
				return MapUtils.createDoomMap(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doHexenMapTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> {
			try {
				return MapUtils.createHexenMap(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doHexenMapTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_HEXEN, (wad) -> {
			try {
				return MapUtils.createHexenMap(wad, "MAP01");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doUDMFMapTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> {
			try {
				return MapUtils.createUDMFMap(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doUDMFMapTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> {
			try {
				return MapUtils.createUDMFMap(wad, "DM01");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomBSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.DOOM, WadUtils.openWadAndGet(TEST_DOOM, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doDoomBSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.DOOM, WadUtils.openWadAndGet(TEST_DOOM, (wad) ->
			 BSPUtils.getBSPFormat(wad, "MAP07")
		));
	}

	@Test
	public void doDoomBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM, (wad) -> {
			try {
				return BSPUtils.createDoomBSPTree(wad, 0);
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
				return BSPUtils.createDoomBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomDeepBSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.DEEP, WadUtils.openWadAndGet(TEST_DOOM_DEEP, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doDoomDeepBSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.DEEP, WadUtils.openWadAndGet(TEST_DOOM_DEEP, (wad) ->
			 BSPUtils.getBSPFormat(wad, "MAP07")
		));
	}

	@Test
	public void doDoomDeepBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_DEEP, (wad) -> {
			try {
				return BSPUtils.createDeepBSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomDeepBSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_DEEP, (wad) -> {
			try {
				return BSPUtils.createDeepBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomXNODBSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.XNOD, WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doDoomXNODBSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.XNOD, WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) ->
			 BSPUtils.getBSPFormat(wad, "MAP07")
		));
	}

	@Test
	public void doDoomXNODBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_XNOD, (wad) -> {
			try {
				return BSPUtils.createXNODBSPTree(wad, 0);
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
				return BSPUtils.createXNODBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZNODBSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.ZNOD, WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doDoomZNODBSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.ZNOD, WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) ->
			 BSPUtils.getBSPFormat(wad, "MAP07")
		));
	}

	@Test
	public void doDoomZNODBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZNOD, (wad) -> {
			try {
				return BSPUtils.createXNODBSPTree(wad, 0);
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
				return BSPUtils.createXNODBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doDoomZGLNBSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.ZGLN, WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doDoomZGLNBSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.ZGLN, WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) ->
			 BSPUtils.getBSPFormat(wad, "MAP07")
		));
	}

	@Test
	public void doDoomZGLNBSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_DOOM_ZGLN, (wad) -> {
			try {
				return BSPUtils.createXGLNBSPTree(wad, 0);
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
				return BSPUtils.createXGLNBSPTree(wad, "MAP07");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doUDMFXGL3BSPTypeTest() throws Exception
	{
		assertEquals(BSPFormat.XGL3, WadUtils.openWadAndGet(TEST_UDMF, (wad) ->
			 BSPUtils.getBSPFormat(wad, 0)
		));
	}

	@Test
	public void doUDMFXGL3BSPTypeTest2() throws Exception
	{
		assertEquals(BSPFormat.XGL3, WadUtils.openWadAndGet(TEST_UDMF, (wad) ->
			 BSPUtils.getBSPFormat(wad, "DM01")
		));
	}

	@Test
	public void doUDMFXGL3BSPTest() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> {
			try {
				return BSPUtils.createXGL3BSPTree(wad, 0);
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

	@Test
	public void doUDMFXGL3BSPTest2() throws Exception
	{
		 assertNotNull(WadUtils.openWadAndGet(TEST_UDMF, (wad) -> {
			try {
				return BSPUtils.createXGL3BSPTree(wad, "DM01");
			} catch (MapException e) {
				System.err.println(e.getClass().getSimpleName() + ": " + e.getLocalizedMessage());
				return null;
			}
		 }));
	}

}
