.class public final Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;
.super Ljava/lang/Object;
.implements LB1/b0;

.field private final context:Landroid/content/Context;
.field private source:Ljava/lang/String;

.method public constructor <init>(Landroid/content/Context;Landroid/net/Uri;)V
    .locals 0
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V
    iput-object p1, p0, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;->context:Landroid/content/Context;
    invoke-virtual {p2}, Landroid/net/Uri;->toString()Ljava/lang/String;
    move-result-object p2
    iput-object p2, p0, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;->source:Ljava/lang/String;
    return-void
.end method

.method public b(LB1/Y;)V
    .locals 2
    iget-object v0, p0, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;->context:Landroid/content/Context;
    iget-object v1, p0, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;->source:Ljava/lang/String;
    invoke-static {v0, v1}, Lcom/jeremykenedy/firetv/ui/WallpaperRecovery;->failed(Landroid/content/Context;Ljava/lang/String;)V
    return-void
.end method

.method public c(I)V
    .locals 0
    return-void
.end method

.method public i(LB1/N;I)V
    .locals 1
    const/4 v0, 0x0
    if-eqz p1, :source_ready
    iget-object p1, p1, LB1/N;->h:LB1/I;
    if-eqz p1, :source_ready
    iget-object p1, p1, LB1/I;->g:Landroid/net/Uri;
    if-eqz p1, :source_ready
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;
    move-result-object v0
    :source_ready
    iput-object v0, p0, Lcom/jeremykenedy/firetv/ui/WallpaperVideoListener;->source:Ljava/lang/String;
    return-void
.end method
