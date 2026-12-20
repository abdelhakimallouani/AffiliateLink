@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {
        "profile :: api",
        "profile :: events",
        "common :: events",
        "common :: exceptions"
    }
)
package ma.youcode.affiliatelink.offer;