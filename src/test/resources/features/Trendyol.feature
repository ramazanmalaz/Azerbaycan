Feature: Uploading products from Excel

  @Trendyol
  Scenario: Uploading products from Excel

        Given navigate to "Trendyol" website
        When log in to Trendyol site
        Then add product to excel list


   @TrendyolUrunAdiyla
   Scenario: Uploading products from Excel

    Given navigate to "Trendyol" website
    When log in to Trendyol site
    Then Add the product to the Excel list with the product name

    @TrendyolApi
    Scenario: Product information update with trendyol API
      Given Trenyol product information with API test
