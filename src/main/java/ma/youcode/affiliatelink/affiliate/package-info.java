@org.springframework.modulith.ApplicationModule(
    allowedDependencies = {
        "profile::api",
        "offer::api",
        "offer::events",
        "common :: exceptions"
    }
)
package ma.youcode.affiliatelink.affiliate;