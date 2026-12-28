# License and redistribution review

The original project code is made available under Apache-2.0 to the extent the owner has the right to license it. Third-party material retains the upstream terms listed in THIRD-PARTY-LICENSES.md. Maven Wrapper retains the upstream NOTICE.

Spring Core embeds patched ASM 9.9.1 and repackaged CGLIB 3.3-series sources. The exact Spring-distributed source is identified by the matching Spring Core 7.1.1 sources artifact. Jackson Core 3.1.9 pins FastDoubleParser 2.0.1. Its Schubfach source comments identify the upstream revision and the additional jsoniter-scala attribution. The inventory links the authoritative build and source evidence. The Spring CGLIB packaging identifies the upstream series rather than an unmodified standalone binary.

The distribution includes upstream terms and notices, including ASM BSD-3-Clause and Jackson's FastDoubleParser and Schubfach materials. It also includes the source availability notice and tagged source for the EPL-2.0 option used for Logback and Jakarta Annotations. The Logback source copy replaces three upstream local path examples and links to the exact tagged archive. Jakarta Annotations source is unchanged. Required third-party author attributions are retained. This audit addresses the identified package obligations and does not certify ownership of original contributions.

Prior package checks and historical evidence belong to a separate private baseline. See FINAL-PRIVACY-VERIFICATION.md for the new release.
