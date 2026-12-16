# Java resource handling and debugging

Two questions guided this work. How do you transform healthcare records without modifying the source object? How can you see the exact state of a Java method while it runs?

## Quick start

Run these from the repository root with a JDK 17 or newer. No server or build step is needed for the two single-file examples.

    java DebugDemo.java
    java RecordDemo.java

The loop sums 1 through 10 and prints 55. The synthetic record example checks flags, dates, missing status, mixed records and pagination. It returns demo-2 and demo-4 followed by page-2. This small model uses standard Java records and does not parse FHIR.

## HAPI FHIR module

[ResourceTools](src/main/java/portfolio/ResourceTools.java) uses the R4 model to read IDs, assign observation codes, update a given name, build a patient, find a next-page link and filter a mixed bundle. An explicit false flag and a missing flag both stay out of the result. Edits return copies so callers can compare old and new values. The module does not perform US Core validation.

Use JDK 17 and Maven 3.9+ to run the [JUnit tests](src/test/java/portfolio/ResourceToolsTest.java). Initial dependency resolution needs internet access. Tests use only fabricated in-memory objects.

    mvn test

## Debugger walkthrough

Open DebugDemo.java in Eclipse or Apache NetBeans. Break on the addition in sumUpTo, inspect the call stack and step over the statement. On iteration four, the accumulator changes from 6 to 10. Repeat in the second IDE and compare the variable views and stack frames.

## Scope

The loop is cleaned from my original debugging exercise. The HAPI helpers, standalone example and tests are portfolio adaptations of concepts from my Java coursework, with a simplified patient builder and synthetic fixtures. No live requests or original course tests are included.
