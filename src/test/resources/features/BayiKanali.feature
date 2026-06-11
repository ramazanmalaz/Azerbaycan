Feature: XML data veri cekme

  @BayiKanali
  Scenario: siteden xml indirme


        Given navigate to "BayiKanali" website
        When log in to BayiKanali site
        Then download all the lists one by one on the BayiKanali page
        And Test Step1
