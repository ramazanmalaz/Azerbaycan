Feature: XML data veri cekme

  @Denge
  Scenario: siteden xml indirme


        Given navigate to "Denge" website
        When log in to Denge site
        Then download all lists one by one
