.class public final Lcom/jeremykenedy/firetv/ui/FeaturedArtworkTitle;
.super Ljava/lang/Object;

.method public static missing(LQ3/S8;LN/Z;)Z
    .locals 1
    iget-object v0, p0, LQ3/S8;->d:Landroid/net/Uri;
    if-eqz v0, :missing
    invoke-interface {p1}, LN/R0;->getValue()Ljava/lang/Object;
    move-result-object v0
    check-cast v0, Ljava/lang/Boolean;
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z
    move-result v0
    return v0
    :missing
    const/4 v0, 0x1
    return v0
.end method

.method public static title(LQ3/S8;Landroid/content/Context;ZZ)Ljava/lang/String;
    .locals 6
    move-object v0, p1
    invoke-virtual {p0}, LQ3/S8;->b()Ljava/lang/String;
    move-result-object v1
    iget-object v2, p0, LQ3/S8;->k:Ljava/lang/String;
    iget-object v3, p0, LQ3/S8;->c:Ljava/lang/String;
    move v4, p2
    move v5, p3
    invoke-static/range {v0 .. v5}, Lcom/jeremykenedy/firetv/ui/FeaturedArtwork;->title(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;ZZ)Ljava/lang/String;
    move-result-object v0
    return-object v0
.end method
