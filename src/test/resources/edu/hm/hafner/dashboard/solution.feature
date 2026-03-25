Feature: Webservices will return the correct content
  Scenario: Client makes call to unbound URL
    When the client calls "/unknown"
    Then the client receives status code of 404
  Scenario Outline: Client makes call to bound URLs
    When the client calls <url>
    Then the client receives status code of 200
    And the content type is "text/html;charset=UTF-8"
    And the view has the name <view>
    Examples:
      | url        | view      |
      | "/"        | "index"   |
      | "/info"    | "info"    |
      | "/reports" | "reports" |
