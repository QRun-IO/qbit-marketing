/*
 * Copyright (c) 2026 Kingsrook, LLC
 * SPDX-License-Identifier: Apache-2.0
 */

/*
 * Copyright 2026 Kingsrook, LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.kingsrook.qbits.marketing;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import com.kingsrook.qqq.backend.core.actions.help.HelpTarget;
import com.kingsrook.qqq.backend.core.model.metadata.help.bundles.HelpBundle;
import com.kingsrook.qqq.backend.core.model.metadata.help.bundles.HelpBundleEntry;
import com.kingsrook.qqq.backend.core.model.metadata.help.bundles.HelpBundleLayer;
import com.kingsrook.qqq.backend.core.model.metadata.help.bundles.HelpBundles;
import com.kingsrook.qqq.backend.core.model.metadata.processes.QProcessMetaData;
import com.kingsrook.qqq.backend.core.testing.HelpBundleAssertions;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;


/*******************************************************************************
 ** The help bundle (help/qbit-marketing.yaml) covers everything the qbit
 ** produces, and every entry is sound. Core's HelpBundleAssertions checks
 ** that the app, every marketing_* table, every non-trivial field and every
 ** process has help, that every key and {{...}} reference resolves and that
 ** summaries are short plain text. Core does not require widget or
 ** possible-value-source coverage, so those are checked here too. QQQ's
 ** generated bulk table processes are core's to document and are not owned.
 *******************************************************************************/
class HelpBundleCoverageTest extends BaseMarketingTest
{
   /*******************************************************************************
    ** The producer registers exactly this qbit's bundle, at the QBIT layer.
    *******************************************************************************/
   @Test
   void testRegisteredBundle()
   {
      assertThat(HelpBundles.of(qInstance).getBundles()).singleElement().satisfies(bundle ->
      {
         assertThat(bundle.getId()).isEqualTo("qbit-marketing");
         assertThat(bundle.getLayer()).isEqualTo(HelpBundleLayer.QBIT);
         assertThat(bundle.getVersion()).isEqualTo(MarketingQBitProducer.VERSION);
      });
   }



   /*******************************************************************************
    ** Core coverage gate over everything the qbit owns.
    *******************************************************************************/
   @Test
   void testCoreCoverageGate()
   {
      HelpBundleAssertions.forInstance(qInstance)
         .bundles(MarketingQBitProducer.HELP_BUNDLE)
         .owning(HelpBundleCoverageTest::ownedByMarketing)
         .assertComplete();
   }



   /*******************************************************************************
    ** The qbit owns its app, marketing_* objects and the processes it produces.
    ** QQQ's generated bulk table processes (no source qbit) are core's to document.
    *******************************************************************************/
   private static boolean ownedByMarketing(HelpTarget target)
   {
      if(target.owner() instanceof QProcessMetaData process && process.getSourceQBitName() == null)
      {
         return (false);
      }
      return (target.name().equals("marketing") || target.name().startsWith("marketing_") || target.name().startsWith("Marketing"));
   }



   /*******************************************************************************
    ** Every widget and possible-value source has an entry, and every entry has
    ** a summary and content.
    *******************************************************************************/
   @Test
   void testWidgetsSourcesAndContent()
   {
      Map<HelpBundles.EntryKey, HelpBundles.WinningEntry> entries = HelpBundles.of(qInstance).resolveWinningEntries();
      List<String>                                       problems = new ArrayList<>();
      TreeSet<String>                                    expected = new TreeSet<>();
      qInstance.getWidgets().keySet().stream().filter(n -> n.startsWith("marketing_")).forEach(n -> expected.add("widget:" + n + ";slot:label"));
      qInstance.getPossibleValueSources().keySet().stream().filter(n -> n.startsWith("marketing_")).forEach(n -> expected.add("possibleValueSource:" + n + ";slot:help"));
      for(String key : expected)
      {
         if(!entries.containsKey(new HelpBundles.EntryKey(key, "ALL_SCREENS")))
         {
            problems.add("missing entry: " + key);
         }
      }
      HelpBundle bundle = HelpBundles.of(qInstance).getBundles().getFirst();
      for(HelpBundleEntry entry : bundle.getEntries())
      {
         if(entry.getSummary() == null || entry.getSummary().isBlank())
         {
            problems.add(entry.getKey() + ": no summary");
         }
         if(entry.getContent() == null || entry.getContent().isBlank())
         {
            problems.add(entry.getKey() + ": no content");
         }
      }
      assertThat(problems).as(problems.size() + " help bundle problem(s):\n" + String.join("\n", problems)).isEmpty();
   }

}
