/*******************************************************************************
 * Copyright (c) 2015-2026 Matt Tropiano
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
import net.mtrop.doom.exception.MapException;
import net.mtrop.doom.map.MapFormat;

public final class MapUtilsTest
{
	private static final File TEST_DOOM = new File("src/test/resources/doommap.wad");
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

}
