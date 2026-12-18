@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {
        "profile :: api",
        "profile :: events",
        "affiliate :: events",
        "common :: exceptions"
    }
)
package ma.youcode.affiliatelink.offer;