Feature: Excel price comparison

  @LastStep
  Scenario: Price comparison of Excel in folder

#           Given Compare prices of Excel in the folder
##           Then Compare two excel spreadsheets and replace matching values.
#           Then Create store Excels according to current status
           And Price and stock updates with Trendyol API
#           When Price and stock updates with Teknosa API
#           Then Send Excel to PttAVM via API
#            And Index data save xml

    @GeminiCheck
    Scenario: Check Excel
            Given Check products in Excel with Gemini

    @GeminiCheck2
    Scenario: Check Product Excel
            Then Check products ean in Excel with Gemini


  @GeminiCheck3
  Scenario: Check Product Excel Way2
    Then Check products ean in Excel with Gemini2

      @Test
      Scenario:  test Step
         Then Test


        @TestTerminal
        Scenario:  test Step terminal
        Given Test Terminal1

          @RandomTest
          Scenario: Random Test
            Given Test Random1


