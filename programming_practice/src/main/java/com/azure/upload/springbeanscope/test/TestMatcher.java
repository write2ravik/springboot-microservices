package com.azure.upload.springbeanscope.test;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TestMatcher {

  public static void main(String[] args) {
    // Example message
    String errorMessage = "Failed to decodeAndParseIntoClass into versionedMessageBody: Unable to parse entity into class UpdateReport. Context: com.daimler.daivb.rup.ruc.vum.api.updatereport.v1_2_0.UpdateReport. Message: Cannot construct instance of `com.daimler.daivb.rup.ruc.vum.api.updatereport.v1_2_0.UpdateReport$ResultType`, problem: RESTART_READY";

    // Regular expression to capture the dynamic parts
    String regex = "Message: Cannot construct instance of `([^`]+)`, problem: ([^\\s]+)";

    // Create the Pattern object
    Pattern pattern = Pattern.compile(regex);
    Matcher matcher = pattern.matcher(errorMessage);

    // Check if the pattern matches
    if (matcher.find()) {
      String className = matcher.group(1);  // The class name part
      String problem = matcher.group(2);    // The problem part

      // Log the extracted message (using System.out for now, replace with your logger)
      System.out.println("Message: Cannot construct instance of `" + className + "`, problem: " + problem);
    } else {
      System.out.println("No match found.");
    }
  }
}

