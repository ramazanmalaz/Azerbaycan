Feature: XML data veri cekme

  @OksitKadio
 Scenario: siteden xml indirme

       And cleanup delete old and redundant files
       And Oksit data save xml
##########
       Given navigate to "apiTest" website
       Then ip Test
       Given navigate to "Kadio" website
       When log in to Kadio site
       Then navigate xml page

       And Kadioglu data save xml
       Then Index data save xml
       Then BayiKanali data save xml
####
######
######
#       And save all data from the XML to Excel for Kadioglu
#       And save all data from the XML to Excel for Oksid
######
       Given Compare prices of Excel in the folder
##       Then Create Teknook XML
       Then Create store Excels according to current status
       Given Matching price competition with reference excel
       And Price and stock updates with Trendyol API
       When Price and stock updates with Teknosa API
       Then Send Excel to PttAVM via API
       When Price and stock updates with N11 API